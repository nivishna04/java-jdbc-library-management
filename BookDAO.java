package com.library.dao;

import com.library.model.Book;
import com.library.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the books table using PreparedStatement. */
public class BookDAO {

    public boolean addBook(String title, String author, String isbn, int copies) throws SQLException {
        String sql = "INSERT INTO books (title, author, isbn, copies_available) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.setInt(4, copies);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Book> getAllBooks() throws SQLException {
        return query("SELECT * FROM books ORDER BY id", null);
    }

    public List<Book> searchByTitle(String keyword) throws SQLException {
        return query("SELECT * FROM books WHERE title LIKE ? ORDER BY title", "%" + keyword + "%");
    }

    public boolean updateCopies(int id, int copies) throws SQLException {
        String sql = "UPDATE books SET copies_available = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, copies);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Book> query(String sql, String param) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"),
                            rs.getString("isbn"), rs.getInt("copies_available")));
                }
            }
        }
        return books;
    }
}
