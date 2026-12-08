package com.library.ui;

import com.library.model.Book;
import com.library.model.TransactionStatus;
import com.library.service.TransactionOperations;
import com.library.service.BookOperations;
import com.library.service.MemberOperations;
import com.library.model.Transaction;
import com.library.exception.TransactionNotFoundException;
import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Member;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class TransactionMenu {

    private final Scanner scanner;
    private final TransactionOperations transactionService;
    private final BookOperations bookService;
    private final MemberOperations memberService;

    public TransactionMenu(
            Scanner scanner,
            TransactionOperations transactionService,
            BookOperations bookService,
            MemberOperations memberService) {

        this.scanner = scanner;
        this.transactionService = transactionService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    private boolean canIssueBook() {
        if (bookService.getAvailableBooks().isEmpty()) {
            System.out.println("No available books in the library.");
            return false;
        }

        if (memberService.getAllMembers().isEmpty()) {
            System.out.println("No members registered yet.");
            return false;
        }

        if (memberService.getAllMembers().stream()
                .noneMatch(Member::isActive)) {
            System.out.println("No active members are registered.");
            return false;
        }

        return true;
    }

    private void issueBook() {
        System.out.println("\n===== ISSUE BOOK =====");

        if (!canIssueBook()) {
            return;
        }

        int bookId;

        while (true) {
            try {
                System.out.print("Enter Book ID: ");
                bookId = Integer.parseInt(scanner.nextLine());

                Book book = bookService.getBookById(bookId);

                if (book.getAvailableCopies() == 0) {
                    System.out.println("No copies available for this book. Select another book.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Enter a numeric Book ID.");
            } catch (BookNotFoundException e) {
                System.out.println("Book not found! Please try again.");
            }
        }

        while (true) {
            System.out.print("Enter Member ID: ");
            String memberId = scanner.nextLine().trim();

            try {
                Transaction transaction = transactionService.issueBook(bookId, memberId);
                System.out.println("\nBook issued successfully!");
                System.out.println("Transaction ID: " + transaction.getTransactionId());
                System.out.println("Issue Date: " + transaction.getIssueDate());
                System.out.println("Due Date: " + transaction.getDueDate());
                return;
            } catch (MemberNotFoundException e) {
                System.out.println("Member not found! Please try again.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Invalid Member ID! Please try again.");
            }
        }
    }

    private boolean hasActiveTransactions() {
        boolean hasActive = transactionService.getAllTransactions()
                .stream()
                .anyMatch(t -> t.getStatus() == TransactionStatus.ISSUED);

        if (!hasActive) {
            System.out.println("No active transactions available for return.");
            return false;
        }

        return true;
    }

    private void returnBook() {
        System.out.println("\n===== RETURN BOOK =====");

        if (!hasActiveTransactions()) {
            return;
        }

        int transactionId;

        while (true) {
            try {
                System.out.print("Enter Transaction ID: ");
                transactionId = Integer.parseInt(scanner.nextLine());

                int id = transactionId;

                Transaction transaction = transactionService.getAllTransactions()
                        .stream()
                        .filter(t -> t.getTransactionId() == id)
                        .findFirst()
                        .orElseThrow(() -> new TransactionNotFoundException(
                                "Transaction not found."
                        ));

                if (transaction.getStatus() == TransactionStatus.RETURNED) {
                    System.out.println("This book has already been returned. Enter another Transaction ID.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Enter a numeric Transaction ID.");
            } catch (TransactionNotFoundException e) {
                System.out.println(e.getMessage());
            }
        }

        try {
            transactionService.returnBook(transactionId);

            System.out.println("\nBook returned successfully!");
            System.out.println("Transaction ID: " + transactionId);

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllTransactions() {
        System.out.println("\n===== ALL TRANSACTIONS =====");

        List<Transaction> transactions = transactionService.getAllTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
            System.out.println("----------------------------------------");
        }

        System.out.println("Total Transactions: " + transactions.size());
    }

    private void viewTransactionsByMember() {
        System.out.println("\n===== TRANSACTIONS BY MEMBER =====");

        List<Transaction> allTransactions = transactionService.getAllTransactions();
        if (allTransactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        Member selectedMember = null;

        while (selectedMember == null) {
            System.out.print("Enter Member Name: ");
            String name = scanner.nextLine().trim();

            if (name.isBlank()) {
                System.out.println("Member name cannot be empty.");
                continue;
            }

            Map<String, Member> membersWithHistory = new LinkedHashMap<>();
            String normalizedName = name.toLowerCase(Locale.ROOT);
            for (Transaction transaction : allTransactions) {
                Member member = transaction.getMember();
                if (member.getName().toLowerCase(Locale.ROOT).contains(normalizedName)) {
                    membersWithHistory.putIfAbsent(
                            member.getMemberId().toUpperCase(Locale.ROOT), member);
                }
            }
            List<Member> matchingMembers = List.copyOf(membersWithHistory.values());

            if (matchingMembers.isEmpty()) {
                System.out.println("No matching member found. Try again.");
                continue;
            }

            if (matchingMembers.size() == 1) {
                selectedMember = matchingMembers.get(0);
                break;
            }

            System.out.println("Multiple members found. Enter your Member ID to identify the correct member.");

            while (true) {
                System.out.print("Enter Member ID: ");
                String memberId = scanner.nextLine().trim();

                selectedMember = matchingMembers.stream()
                        .filter(member -> member.getMemberId().equalsIgnoreCase(memberId))
                        .findFirst()
                        .orElse(null);

                if (selectedMember != null) {
                    break;
                }

                System.out.println("Member ID doesn't match the search results. Try again.");
            }
        }

        List<Transaction> transactions =
                transactionService.getTransactionsByMember(selectedMember.getMemberId());

        if (transactions.isEmpty()) {
            System.out.println("No transaction history found for this member.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
            System.out.println("----------------------------------------");
        }

        System.out.println("Total Transactions: " + transactions.size());
    }


    private void viewTransactionsByBook() {
        System.out.println("\n===== TRANSACTIONS BY BOOK =====");

        List<Transaction> allTransactions = transactionService.getAllTransactions();
        if (allTransactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        Book selectedBook = null;

        while (selectedBook == null) {
            System.out.print("Enter Book Title: ");
            String title = scanner.nextLine().trim();

            if (title.isBlank()) {
                System.out.println("Book title cannot be empty.");
                continue;
            }

            Map<Integer, Book> booksWithHistory = new LinkedHashMap<>();
            String normalizedTitle = title.toLowerCase(Locale.ROOT);
            for (Transaction transaction : allTransactions) {
                Book book = transaction.getBook();
                if (book.getTitle().toLowerCase(Locale.ROOT).contains(normalizedTitle)) {
                    booksWithHistory.putIfAbsent(book.getId(), book);
                }
            }
            List<Book> matchingBooks = List.copyOf(booksWithHistory.values());

            if (matchingBooks.isEmpty()) {
                System.out.println("No matching book found. Try again.");
                continue;
            }

            if (matchingBooks.size() == 1) {
                selectedBook = matchingBooks.get(0);
                break;
            }

            System.out.println("Multiple books found. Enter Book ID to identify the correct book.");

            while (true) {
                System.out.print("Enter Book ID: ");

                try {
                    int bookId = Integer.parseInt(scanner.nextLine().trim());

                    selectedBook = matchingBooks.stream()
                            .filter(book -> book.getId() == bookId)
                            .findFirst()
                            .orElse(null);

                    if (selectedBook != null) {
                        break;
                    }

                    System.out.println("Book ID doesn't match the search results. Try again.");

                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Enter a numeric Book ID.");
                }
            }
        }

        List<Transaction> transactions =
                transactionService.getTransactionsByBook(selectedBook.getId());

        if (transactions.isEmpty()) {
            System.out.println("No transaction history found for this book.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
            System.out.println("----------------------------------------");
        }

        System.out.println("Total Transactions: " + transactions.size());
    }

    private void viewActiveTransactions() {
        System.out.println("\n===== ACTIVE TRANSACTIONS =====");

        List<Transaction> transactions =
                transactionService.getActiveTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No active transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
            System.out.println("----------------------------------------");
        }

        System.out.println("Total Active Transactions: " + transactions.size());
    }

    private void viewOverdueTransactions() {
        System.out.println("\n===== OVERDUE TRANSACTIONS =====");

        List<Transaction> transactions =
                transactionService.getOverdueTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No overdue transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
            System.out.println("----------------------------------------");
        }

        System.out.println("Total Overdue Transactions: " + transactions.size());
    }

    private void calculateFine() {
        System.out.println("\n===== CALCULATE FINE =====");

        if (transactionService.getAllTransactions().isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        int transactionId;

        while (true) {
            try {
                System.out.print("Enter Transaction ID: ");
                transactionId = Integer.parseInt(scanner.nextLine().trim());

                long fine = transactionService.getFine(transactionId);

                System.out.println("\nFine Details");
                System.out.println("Transaction ID: " + transactionId);
                System.out.println("Fine Amount: ₹" + fine);
                return;

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Enter a numeric Transaction ID.");
            } catch (TransactionNotFoundException e) {
                System.out.println("Transaction not found. Try again.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void showMenu() {
        boolean running = true;

        while (running) {
            ConsoleUI.clearScreen();

            ConsoleUI.printHeader("TRANSACTION MANAGEMENT");

            System.out.println("1. Issue Book");
            System.out.println("2. Return Book");
            System.out.println("3. View All Transactions");
            System.out.println("4. View Transactions by Member");
            System.out.println("5. View Transactions by Book");
            System.out.println("6. View Active Transactions");
            System.out.println("7. View Overdue Transactions");
            System.out.println("8. Calculate Fine");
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
                    issueBook();
                    break;
                case 2:
                    returnBook();
                    break;
                case 3:
                    viewAllTransactions();
                    break;
                case 4:
                    viewTransactionsByMember();
                    break;
                case 5:
                    viewTransactionsByBook();
                    break;
                case 6:
                    viewActiveTransactions();
                    break;
                case 7:
                    viewOverdueTransactions();
                    break;
                case 8:
                    calculateFine();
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
}
