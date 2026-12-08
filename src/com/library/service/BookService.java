
package com.library.service;

import com.library.model.Book;

import com.library.repo.BookRepository;
import com.library.repo.ActiveTransactionLookup;

import com.library.exception.BookNotFoundException;
import com.library.repo.TransactionRepository;

import java.util.ArrayList;
import java.util.List;

public class BookService implements BookOperations {

    private final BookRepository bookRepo;
    private final ActiveTransactionLookup activeTransactions;
    private int nextBookId = 1;

    public BookService(BookRepository bookRepo, ActiveTransactionLookup activeTransactions) {
        this.bookRepo = bookRepo;
        this.activeTransactions = activeTransactions;
    }

    public Book addBook(String title, String author, String category, int totalCopies) {
        if (nextBookId <= 0) {
            throw new IllegalStateException("Book ID capacity has been exhausted.");
        }

        if (totalCopies <= 0) {
            throw new IllegalArgumentException("Total copies must be positive.");
        }

        Book book = new Book(
                nextBookId,
                title,
                author,
                category,
                totalCopies,
                totalCopies
        );

        bookRepo.save(book);
        nextBookId++;

        return book;
    }

    public Book getBookById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Book ID must be positive.");
        }

        Book book = bookRepo.findById(id);

        if (book == null) {
            throw new BookNotFoundException("Book not found with ID: " + id);
        }

        return book;
    }

    public void updateBook(int id, String title, String author, String category) {
        Book book = getBookById(id);

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        String newTitle = title.trim();
        String newAuthor = author.trim();
        String newCategory = category.trim();

        if (book.getTitle().equals(newTitle)
                && book.getAuthor().equals(newAuthor)
                && book.getCategory().equals(newCategory)) {
            throw new IllegalArgumentException("No changes detected.");
        }

        book.updateDetails(newTitle, newAuthor, newCategory);
    }

    public void deleteBook(int id) {
        Book book = getBookById(id);

        if (activeTransactions.hasActiveTransactionsForBook(book.getId())) {
            throw new IllegalStateException(
                    "Cannot delete a book with active transactions."
            );
        }

        if (!bookRepo.deleteById(book.getId())) {
            throw new IllegalStateException("Unable to delete book.");
        }
    }

    public List<Book> searchByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        return bookRepo.findByTitle(title);
    }

    public List<Book> getAllBooks() {
        return bookRepo.findAll();
    }

    public List<Book> getAvailableBooks() {
        List<Book> availableBooks = new ArrayList<>();

        for (Book book : bookRepo.findAll()) {
            if (book.getAvailableCopies() > 0) {
                availableBooks.add(book);
            }
        }

        return availableBooks;
    }

    public void addCopies(int id, int quantity) {
        Book book = getBookById(id);
        book.addCopies(quantity);
    }
}
