package com.library.test;

import com.library.exception.BookNotFoundException;
import com.library.model.Book;
import com.library.repo.BookRepo;
import com.library.repo.TransactionRepo;
import com.library.service.BookService;

public class BookServiceTest {

    public static void main(String[] args) {

        BookRepo repository = new BookRepo();
        TransactionRepo transactionRepo = new TransactionRepo();

        BookService ser = new BookService(repository, transactionRepo);

        Book b1 = ser.addBook("Java", "James Gosling", "Programming", 5);
        Book b2 = ser.addBook("Python", "Guido van Rossum", "Programming", 3);
        Book b3 = ser.addBook("Clean Code", "Robert Martin", "Software", 4);

        System.out.println(b1.getId());
        System.out.println(b2.getId());
        System.out.println(b3.getId());



    }
}