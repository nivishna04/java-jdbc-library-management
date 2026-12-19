package com.library;

import com.library.dao.BookDAO;
import com.library.dao.MemberDAO;
import com.library.service.LoanService;

import java.sql.SQLException;
import java.util.Scanner;

/** Command-line entry point for the Library Management System. */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final BookDAO books = new BookDAO();
    private static final MemberDAO members = new MemberDAO();
    private static final LoanService loans = new LoanService();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. Add book        2. List books      3. Search books");
            System.out.println("4. Update copies   5. Delete book");
            System.out.println("6. Add member      7. List members    8. Delete member");
            System.out.println("9. Issue book     10. Return book    11. Active loans");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> System.out.println(books.addBook(ask("Title: "), ask("Author: "), ask("ISBN: "),
                            askInt("Copies: ")) ? "Book added." : "Failed.");
                    case "2" -> books.getAllBooks().forEach(System.out::println);
                    case "3" -> books.searchByTitle(ask("Keyword: ")).forEach(System.out::println);
                    case "4" -> System.out.println(books.updateCopies(askInt("Book id: "), askInt("New copies: "))
                            ? "Updated." : "Book not found.");
                    case "5" -> System.out.println(books.deleteBook(askInt("Book id: ")) ? "Deleted." : "Book not found.");
                    case "6" -> System.out.println(members.addMember(ask("Name: "), ask("Email: ")) ? "Member added." : "Failed.");
                    case "7" -> members.getAllMembers().forEach(System.out::println);
                    case "8" -> System.out.println(members.deleteMember(askInt("Member id: ")) ? "Deleted." : "Member not found.");
                    case "9" -> { loans.issueBook(askInt("Member id: "), askInt("Book id: ")); System.out.println("Book issued."); }
                    case "10" -> { loans.returnBook(askInt("Loan id: ")); System.out.println("Book returned."); }
                    case "11" -> loans.printActiveLoans();
                    case "0" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String ask(String prompt) { System.out.print(prompt); return in.nextLine().trim(); }
    private static int askInt(String prompt) { return Integer.parseInt(ask(prompt)); }
}
