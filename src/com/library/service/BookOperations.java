package com.library.service;

import com.library.model.Book;
import java.util.List;

public interface BookOperations {
    Book addBook(String title, String author, String category, int totalCopies);
    Book getBookById(int id);
    void updateBook(int id, String title, String author, String category);
    void deleteBook(int id);
    List<Book> searchByTitle(String title);
    List<Book> getAllBooks();
    List<Book> getAvailableBooks();
    void addCopies(int id, int quantity);
}
