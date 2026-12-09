package com.library.ui;

import java.util.List;

import java.util.Scanner;

public class ConsoleUI {

    public static void printTable(String[] headers, List<String[]> rows) {
        int[] widths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            widths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < widths.length; i++) {
                widths[i] = Math.max(widths[i], row[i].length());
            }
        }

        printTableBorder(widths);
        printTableRow(headers, widths);
        printTableBorder(widths);
        for (String[] row : rows) {
            printTableRow(row, widths);
        }
        printTableBorder(widths);
    }

    private static void printTableRow(String[] values, int[] widths) {
        System.out.print("| ");
        for (int i = 0; i < values.length; i++) {
            System.out.printf("%-" + widths[i] + "s | ", values[i]);
        }
        System.out.println();
    }

    private static void printTableBorder(int[] widths) {
        for (int width : widths) {
            System.out.print("+" + "-".repeat(width + 2));
        }
        System.out.println("+");
    }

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
