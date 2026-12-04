package com.library.service;

import com.library.model.Book;
import com.library.repo.BookRepo;
import com.library.repo.TransactionRepo;

import java.util.ArrayList;
import java.util.List;

import com.library.exception.BookNotFoundException;

public class BookService {

    private final BookRepo bookRepo;
    private final TransactionRepo transactionRepo;
    private int nextBookId = 1;


    public BookService(BookRepo bookRepo, TransactionRepo transactionRepo) {
        this.bookRepo = bookRepo;
        this.transactionRepo = transactionRepo;
    }

    public Book addBook(String title, String author, String category, int totalCopies) {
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
        if(id <= 0) {
            throw new IllegalArgumentException("Book ID must be positive");
        }

        Book book = bookRepo.findById(id);

        if(book == null) {
            throw new BookNotFoundException("Book not found with ID: " + id);
        }
        return book;
    }

    public void updateBook(int id, String title, String author, String category) {
        Book book = getBookById(id);

        if(title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if(author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        if(category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }

        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
    }

    public void deleteBook(int id) {
        getBookById(id);

        if (!transactionRepo.findActiveByBookId(id).isEmpty()) {
            throw new IllegalStateException("Cannot delete a book with active transactions");
        }

        if (!bookRepo.deleteById(id)) {
            throw new IllegalStateException("Unable to delete book");
        }
    }

    public List<Book> searchByTitle(String title) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        return bookRepo.findByTitle(title.trim());
    }

    public List<Book> getAllBooks() {
        return bookRepo.findAll();
    }

    public List<Book> getAvailableBooks() {
        List<Book> availableBooks = new ArrayList<>();

        for(Book book : bookRepo.findAll()) {
            if(book.getAvailableCopies() > 0) {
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
