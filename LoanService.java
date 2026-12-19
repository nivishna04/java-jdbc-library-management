package com.library.service;

import com.library.util.DBConnection;

import java.sql.*;

/**
 * Issue and return books using JDBC transactions.
 * Each operation touches two tables (books + loans), so both changes
 * must commit together or roll back together.
 */
public class LoanService {

    public void issueBook(int memberId, int bookId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int copies;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT copies_available FROM books WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Book not found: " + bookId);
                        copies = rs.getInt(1);
                    }
                }
                if (copies <= 0) throw new SQLException("No copies available.");

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET copies_available = copies_available - 1 WHERE id = ?")) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO loans (book_id, member_id, issued_on) VALUES (?, ?, CURDATE())")) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void returnBook(int loanId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int bookId;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT book_id FROM loans WHERE id = ? AND returned_on IS NULL FOR UPDATE")) {
                    ps.setInt(1, loanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("No active loan with id " + loanId);
                        bookId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE loans SET returned_on = CURDATE() WHERE id = ?")) {
                    ps.setInt(1, loanId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET copies_available = copies_available + 1 WHERE id = ?")) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void printActiveLoans() throws SQLException {
        String sql = "SELECT l.id, b.title, m.name, l.issued_on FROM loans l "
                   + "JOIN books b ON b.id = l.book_id JOIN members m ON m.id = l.member_id "
                   + "WHERE l.returned_on IS NULL ORDER BY l.id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("LoanID  Book                           Member               Issued");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-7d %-30s %-20s %s%n",
                        rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDate(4));
            }
            if (!any) System.out.println("(no active loans)");
        }
    }
}
