package com.library.repo;

import com.library.model.Book;

import java.util.ArrayList;

import java.util.List;

public class BookRepo {
    private ArrayList<Book> books = new ArrayList<>();

    public void save(Book book) {
        books.add(book);
    }

    public Book findById(int id) {
        for(Book book : books) {
            if(book.getId() == id) {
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

        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title)) {
                result.add(book);
            }
        }

        return result;
    }

    public boolean deleteById(int id) {

        Book book = findById(id);

        if (book == null) {
            return false;
        }

        books.remove(book);
        return true;
    }
}
