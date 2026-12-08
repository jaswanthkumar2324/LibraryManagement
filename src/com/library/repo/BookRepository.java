package com.library.repo;

import com.library.model.Book;

import java.util.List;

public interface BookRepository {
    void save(Book book);
    Book findById(int id);
    List<Book> findByTitle(String title);
    List<Book> findAll();
    boolean deleteById(int id);
}
