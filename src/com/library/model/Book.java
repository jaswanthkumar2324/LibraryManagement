
package com.library.model;

public class Book {

    private final int id;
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

        validateTitle(title);

        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        validateCategory(category);

        if (totalCopies <= 0) {
            throw new IllegalArgumentException("Total copies must be positive.");
        }

        if (availableCopies < 0) {
            throw new IllegalArgumentException("Available copies cannot be negative.");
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

    public void updateDetails(String title, String author, String category) {
        validateTitle(title);
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }
        validateCategory(category);
        this.title = title.trim();
        this.author = author.trim();
        this.category = category.trim();
    }

    private static void validateCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }
        if (category.codePoints().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException("Category must contain at least one letter");
        }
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

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        if (!title.matches(".*\\p{L}.*")) {
            throw new IllegalArgumentException(
                    "Book title must contain at least one letter."
            );
        }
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

