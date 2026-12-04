
package com.library.model;

public class Book {

    private int id;
    private String title;
    private String author;
    private String category;
    private int availableCopies;
    private int totalCopies;

    // Constructor
    public Book(int id, String title, String author, String category,
                int availableCopies, int totalCopies) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Book ID");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }

        if (totalCopies < 0 || availableCopies < 0) {
            throw new IllegalArgumentException("Copies cannot be negative");
        }

        if (availableCopies > totalCopies) {
            throw new IllegalArgumentException(
                    "Available copies cannot exceed total copies");
        }

        this.id = id;
        this.title = title.trim();
        this.author = author.trim();
        this.category = category.trim();
        this.availableCopies = availableCopies;
        this.totalCopies = totalCopies;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    // Setters
    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }
        this.author = author.trim();
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }
        this.category = category.trim();
    }

    // Add new copies
    public void addCopies(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive");
        }

        if (quantity > Integer.MAX_VALUE - totalCopies) {
            throw new IllegalArgumentException("Copy count overflow");
        }

        if (quantity > Integer.MAX_VALUE - availableCopies) {
            throw new IllegalArgumentException("Available copy count overflow");
        }

        totalCopies += quantity;
        availableCopies += quantity;
    }

    // Issue a book copy
    public void issueCopy() {

        if (availableCopies <= 0) {
            throw new IllegalStateException("No copies available");
        }

        availableCopies--;
    }

    // Return a book copy
    public void returnCopy() {

        if (availableCopies >= totalCopies) {
            throw new IllegalStateException(
                    "All copies are already available");
        }

        availableCopies++;
    }

    // Display book details
    public void displayDetails() {

        System.out.println("Book ID         : " + id);
        System.out.println("Title           : " + title);
        System.out.println("Author          : " + author);
        System.out.println("Category        : " + category);
        System.out.println("Total Copies    : " + totalCopies);
        System.out.println("Available Copies: " + availableCopies);
    }

    @Override
    public String toString() {
        return "Book [ID=" + id
                + ", Title=" + title
                + ", Author=" + author
                + ", Category=" + category
                + ", Total Copies=" + totalCopies
                + ", Available Copies=" + availableCopies + "]";
    }
}
