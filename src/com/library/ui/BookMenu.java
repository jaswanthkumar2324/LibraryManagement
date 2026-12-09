package com.library.ui;

import com.library.service.BookOperations;
import com.library.model.Book;
import com.library.exception.BookNotFoundException;

import java.util.List;
import java.util.Scanner;
import com.library.ui.ConsoleUI;

public class BookMenu {

    private final Scanner scanner;
    private final BookOperations bookService;

    public BookMenu(Scanner scanner, BookOperations bookService) {
        this.scanner = scanner;
        this.bookService = bookService;
    }

    public void showMenu() {
        boolean running = true;


        while (running) {
            ConsoleUI.clearScreen();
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
                ConsoleUI.pauseForEnter(scanner);
                continue;
            }

            ConsoleUI.clearScreen();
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

            if (choice != 0) {
                ConsoleUI.pauseForEnter(scanner);
            }
        }
    }


    private void addBook() {
        System.out.println("\n===== ADD NEW BOOK =====");

        String title;

        while (true) {
            System.out.print("Enter Book Title: ");
            title = scanner.nextLine();

            if (title.isBlank()) {
                System.out.println("Title cannot be empty. Try again.");
                continue;
            }

            if (!title.matches(".*\\p{L}.*")) {
                System.out.println("Book title must contain at least one letter. Try again.");
                continue;
            }

            break;
        }

        String author;

        while (true) {
            System.out.print("Enter Author Name: ");
            author = scanner.nextLine();

            if (author.isBlank()) {
                System.out.println("Author cannot be empty. Try again.");
                continue;
            }

            break;
        }

        String category;

        while (true) {
            System.out.print("Enter Category: ");
            category = scanner.nextLine();

            if (category.isBlank()) {
                System.out.println("Category cannot be empty. Try again.");
                continue;
            }
            if (category.codePoints().noneMatch(Character::isLetter)) {
                System.out.println("Category must contain at least one letter. Try again.");
                continue;
            }

            break;
        }

        int totalCopies;

        while (true) {
            System.out.print("Enter Total Copies: ");

            try {
                totalCopies = Integer.parseInt(scanner.nextLine());

                if (totalCopies <= 0) {
                    System.out.println("Copies must be greater than zero. Try again.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number. Try again.");
            }
        }

        try {
            Book book = bookService.addBook(
                    title, author, category, totalCopies
            );

            System.out.println("Book added successfully!");
            System.out.println("Generated Book ID: " + book.getId());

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

        ConsoleUI.printTable(new String[]{"ID", "Title", "Author", "Category", "Total Copies", "Available Copies"},
                books.stream().map(book -> new String[]{
                        String.valueOf(book.getId()), book.getTitle(), book.getAuthor(), book.getCategory(),
                        String.valueOf(book.getTotalCopies()), String.valueOf(book.getAvailableCopies())
                }).toList());
    }


    private void searchBook() {
        System.out.println("\n===== SEARCH BOOK =====");

        String title;
        while (true) {
            System.out.print("Enter Book Title: ");
            title = scanner.nextLine().trim();
            if (title.isBlank()) {
                System.out.println("Title cannot be empty. Try again.");
            } else {
                break;
            }
        }

        try {
            List<Book> books = bookService.searchByTitle(title);

            if (books.isEmpty()) {
                System.out.println("No books found with title: " + title);
                return;
            }

            ConsoleUI.printTable(new String[]{"ID", "Title", "Author", "Category", "Total Copies", "Available Copies"},
                    books.stream().map(book -> new String[]{
                            String.valueOf(book.getId()), book.getTitle(), book.getAuthor(), book.getCategory(),
                            String.valueOf(book.getTotalCopies()), String.valueOf(book.getAvailableCopies())
                    }).toList());

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateBook() {
        System.out.println("\n===== UPDATE BOOK =====");

        if (bookService.getAllBooks().isEmpty()) {
            System.out.println("No books registered. Add a book first.");
            return;
        }

        int id;
        while (true) {
            try {
                System.out.print("Enter Book ID: ");
                id = Integer.parseInt(scanner.nextLine().trim());
                bookService.getBookById(id);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid Book ID.");
            } catch (BookNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        String title;
        while (true) {
            System.out.print("Enter New Title: ");
            title = scanner.nextLine().trim();
            if (title.isBlank()) {
                System.out.println("Title cannot be empty. Try again.");
            } else if (!title.matches(".*\\p{L}.*")) {
                System.out.println("Book title must contain at least one letter. Try again.");
            } else {
                break;
            }
        }

        String author;
        while (true) {
            System.out.print("Enter New Author: ");
            author = scanner.nextLine().trim();
            if (author.isBlank()) {
                System.out.println("Author cannot be empty. Try again.");
            } else {
                break;
            }
        }

        String category;
        while (true) {
            System.out.print("Enter New Category: ");
            category = scanner.nextLine().trim();
            if (category.isBlank()) {
                System.out.println("Category cannot be empty. Try again.");
            } else if (category.codePoints().noneMatch(Character::isLetter)) {
                System.out.println("Category must contain at least one letter. Try again.");
            } else {
                break;
            }
        }

        try {
            bookService.updateBook(id, title, author, category);
            System.out.println("Book updated successfully!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void deleteBook() {
        System.out.println("\n===== DELETE BOOK =====");

        if (bookService.getAllBooks().isEmpty()) {
            System.out.println("No books registered. Add a book first.");
            return;
        }

        while (true) {
            try {
                System.out.print("Enter Book ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());

                bookService.deleteBook(id);

                System.out.println("Book deleted successfully!");
                return;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid Book ID.");
            } catch (BookNotFoundException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
                return;
            }
        }
    }


    private void addCopies() {
        System.out.println("\n===== ADD BOOK COPIES =====");

        if (bookService.getAllBooks().isEmpty()) {
            System.out.println("No books registered. Add a book first.");
            return;
        }

        while (true) {
            try {
                System.out.print("Enter Book ID: ");
                int id = Integer.parseInt(scanner.nextLine());

                bookService.getBookById(id);

                while (true) {
                    System.out.print("Enter Number of Copies: ");

                    try {
                        int quantity = Integer.parseInt(scanner.nextLine());

                        bookService.addCopies(id, quantity);

                        System.out.println("Copies added successfully!");
                        return;

                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number. Try again.");
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid Book ID. Try again.");
            } catch (BookNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

}

