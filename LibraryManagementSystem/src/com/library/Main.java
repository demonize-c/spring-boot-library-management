package com.library;

import java.util.List;
import java.util.Scanner;

import com.library.exception.BookNotAvailableException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.service.LibraryService;

public class Main {

    private static final LibraryService service = new LibraryService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addBook(); break;
                case "2": listBooks(); break;
                case "3": registerMember(); break;
                case "4": listMembers(); break;
                case "5": issueBook(); break;
                case "6": returnBook(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid choice, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n=== Library Management System ===");
        System.out.println("1. Add Book");
        System.out.println("2. List Books");
        System.out.println("3. Register Member");
        System.out.println("4. List Members");
        System.out.println("5. Issue Book");
        System.out.println("6. Return Book");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        service.addBook(title, author, isbn);
        System.out.println("Book added.");
    }

    private static void listBooks() {
        List<Book> books = service.getAllBooks();
        books.forEach(System.out::println);
    }

    private static void registerMember() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        service.registerMember(name, email, phone);
        System.out.println("Member registered.");
    }

    private static void listMembers() {
        List<Member> members = service.getAllMembers();
        members.forEach(System.out::println);
    }

    private static void issueBook() {
        System.out.print("Book ID: ");
        int bookId = Integer.parseInt(scanner.nextLine());
        System.out.print("Member ID: ");
        int memberId = Integer.parseInt(scanner.nextLine());
        try {
            service.issueBook(bookId, memberId);
            System.out.println("Book issued successfully.");
        } catch (BookNotAvailableException | MemberNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void returnBook() {
        System.out.print("Book ID: ");
        int bookId = Integer.parseInt(scanner.nextLine());
        try {
            service.returnBook(bookId);
            System.out.println("Book returned successfully.");
        } catch (BookNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
