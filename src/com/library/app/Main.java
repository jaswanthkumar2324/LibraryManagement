
package com.library.app;

import com.library.repo.BookRepo;
import com.library.repo.MemberRepo;
import com.library.repo.TransactionRepo;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.ui.BookMenu;
import com.library.ui.MemberMenu;
import com.library.service.TransactionService;
import com.library.ui.TransactionMenu;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BookRepo bookRepo = new BookRepo();
    private static final TransactionRepo transactionRepo = new TransactionRepo();
    private static final BookService bookService =
            new BookService(bookRepo, transactionRepo);
    private static final MemberRepo memberRepo = new MemberRepo();
    private static final MemberService memberService =
            new MemberService(memberRepo, transactionRepo);
    private static final TransactionService transactionService =
            new TransactionService(transactionRepo, bookService, memberService);
    private static final BookMenu bookMenu =
            new BookMenu(scanner, bookService);
    private static final MemberMenu memberMenu =
            new MemberMenu(scanner, memberService);
    private static final TransactionMenu transactionMenu =
            new TransactionMenu(scanner, transactionService, bookService, memberService);

    public static void main(String[] args) {
        mainMenu();
    }

    private static void mainMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Book Management");
            System.out.println("2. Member Management");
            System.out.println("3. Transaction Management");
            System.out.println("0. Exit Application");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }



            switch (choice) {
                case 1:
                    bookMenu.showMenu();
                    break;

                case 2:
                    memberMenu.showMenu();
                    break;

                case 3:
                    transactionMenu.showMenu();
                    break;

                case 0:
                    running = false;
                    System.out.println("Thank you for using Library Management System!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
