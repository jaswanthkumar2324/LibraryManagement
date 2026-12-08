
package com.library.repo;

import com.library.model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookRepo implements BookRepository{

    private final List<Book> books = new ArrayList<>();

    public void save(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }

        if (existsById(book.getId())) {
            throw new IllegalArgumentException("Book ID already exists.");
        }

        books.add(book);
    }

    public Book findById(int id) {
        for (Book book : books) {
            if (book.getId() == id) {
                return book;
            }
        }
        return null;
    }

    public boolean existsById(int id) {
        return findById(id) != null;
    }

    public List<Book> findAll() {
        return new ArrayList<>(books);
    }

    public List<Book> findByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        String searchTitle = title.trim().toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            if (book.getTitle().toLowerCase(Locale.ROOT)
                    .contains(searchTitle)) {
                result.add(book);
            }
        }

        return result;
    }

    public boolean deleteById(int id) {
        return books.removeIf(book -> book.getId() == id);
    }
}
