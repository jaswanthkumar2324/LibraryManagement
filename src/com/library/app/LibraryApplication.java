package com.library.app;

import com.library.repo.BookRepo;
import com.library.repo.BookRepository;
import com.library.repo.MemberRepo;
import com.library.repo.MemberRepository;
import com.library.repo.TransactionRepo;
import com.library.repo.TransactionRepository;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.service.TransactionService;
import com.library.ui.BookMenu;
import com.library.ui.ConsoleUI;
import com.library.ui.MemberMenu;
import com.library.ui.TransactionMenu;

import java.util.Scanner;

public class LibraryApplication {
    private final Scanner scanner = new Scanner(System.in);
    private final BookRepository bookRepository = new BookRepo();
    private final MemberRepository memberRepository = new MemberRepo();
    private final TransactionRepository transactionRepository = new TransactionRepo();

    private final BookService bookService = new BookService(bookRepository, transactionRepository);
    private final MemberService memberService = new MemberService(memberRepository, transactionRepository);
    private final TransactionService transactionService =
            new TransactionService(transactionRepository, bookRepository, memberRepository);

    private final BookMenu bookMenu = new BookMenu(scanner, bookService);
    private final MemberMenu memberMenu = new MemberMenu(scanner, memberService);
    private final TransactionMenu transactionMenu =
            new TransactionMenu(scanner, transactionService, bookService, memberService);

    public void run() {
        boolean running = true;
        while (running) {
            ConsoleUI.clearScreen();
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
                ConsoleUI.pauseForEnter(scanner);
                continue;
            }

            ConsoleUI.clearScreen();
            switch (choice) {
                case 1 -> bookMenu.showMenu();
                case 2 -> memberMenu.showMenu();
                case 3 -> transactionMenu.showMenu();
                case 0 -> {
                    running = false;
                    System.out.println("Thank you for using Library Management System!");
                }
                default -> System.out.println("Invalid choice. Try again.");
            }

            if (choice < 0 || choice > 3) {
                ConsoleUI.pauseForEnter(scanner);
            }
        }
    }
}
