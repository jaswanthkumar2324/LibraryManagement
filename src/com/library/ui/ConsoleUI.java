package com.library.ui;

import java.util.Scanner;

public class ConsoleUI {

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void printHeader(String title) {
        System.out.println("========================================");
        System.out.println("       " + title);
        System.out.println("========================================");
    }

    public static void printMessage(String message) {
        System.out.println("\n" + message);
        System.out.println("========================================");
    }

    public static void pauseForEnter(Scanner scanner) {
        System.out.print("\nPress Enter to continue...");
        System.out.flush();
        scanner.nextLine();
    }
}
