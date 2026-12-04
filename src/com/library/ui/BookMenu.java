package com.library.ui;

import com.library.service.BookService;
import com.library.model.Book;
import com.library.exception.BookNotFoundException;

import java.util.List;
import java.util.Scanner;
import com.library.ui.ConsoleUI;

public class BookMenu {

    private final Scanner scanner;
    private final BookService bookService;

    public BookMenu(Scanner scanner, BookService bookService) {
        this.scanner = scanner;
        this.bookService = bookService;
    }

    public void showMenu() {
        ConsoleUI.clearScreen();
        boolean running = true;


        while (running) {
            System.out.println("\n===== BOOK MANAGEMENT =====");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Search Book");
            System.out.println("4. Update Book");
            System.out.println("5. Delete Book");
            System.out.println("6. Add Copies");
            System.out.println("0. Go Back");
            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    viewBooks();
                    break;
                case 3:
                    searchBook();
                    break;
                case 4:
                    updateBook();
                    break;
                case 5:
                    deleteBook();
                    break;
                case 6:
                    addCopies();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void addBook() {
        System.out.println("\n===== ADD NEW BOOK =====");

        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine();

        System.out.print("Enter Author Name: ");
        String author = scanner.nextLine();

        System.out.print("Enter Category: ");
        String category = scanner.nextLine();

        System.out.print("Enter Total Copies: ");
        int totalCopies;

        try {
            totalCopies = Integer.parseInt(scanner.nextLine());

            if (totalCopies <= 0) {
                System.out.println("Copies must be greater than zero.");
                return;
            }

            Book book = bookService.addBook(
                    title, author, category, totalCopies
            );

            System.out.println("Book added successfully!");
            System.out.println("Generated Book ID: " + book.getId());

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void viewBooks() {
        System.out.println("\n===== ALL BOOKS =====");

        List<Book> books = bookService.getAllBooks();

        if (books.isEmpty()) {
            System.out.println("No books available in the library.");
            return;
        }

        for (Book book : books) {
            System.out.println("----------------------------");
            System.out.println(book);
        }

        System.out.println("----------------------------");
    }


    private void searchBook() {
        System.out.println("\n===== SEARCH BOOK =====");

        System.out.print("Enter Book Title: ");
        String title = scanner.nextLine();

        try {
            List<Book> books = bookService.searchByTitle(title);

            if (books.isEmpty()) {
                System.out.println("No books found with title: " + title);
                return;
            }

            for (Book book : books) {
                System.out.println("----------------------------");
                System.out.println(book);
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateBook() {
        System.out.println("\n===== UPDATE BOOK =====");

        try {
            System.out.print("Enter Book ID: ");
            int id = Integer.parseInt(scanner.nextLine());

            bookService.getBookById(id);

            System.out.print("Enter New Title: ");
            String title = scanner.nextLine();

            System.out.print("Enter New Author: ");
            String author = scanner.nextLine();

            System.out.print("Enter New Category: ");
            String category = scanner.nextLine();

            bookService.updateBook(id, title, author, category);

            System.out.println("Book updated successfully!");

        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid Book ID.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void deleteBook() {
        System.out.println("\n===== DELETE BOOK =====");

        try {
            System.out.print("Enter Book ID: ");
            int id = Integer.parseInt(scanner.nextLine());

            bookService.deleteBook(id);

            System.out.println("Book deleted successfully!");

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid Book ID.");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addCopies() {
        System.out.println("\n===== ADD BOOK COPIES =====");

        try {
            System.out.print("Enter Book ID: ");
            int id = Integer.parseInt(scanner.nextLine());

            bookService.getBookById(id);

            System.out.print("Enter Number of Copies: ");
            int quantity = Integer.parseInt(scanner.nextLine());

            bookService.addCopies(id, quantity);

            System.out.println("Copies added successfully!");

        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers.");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}