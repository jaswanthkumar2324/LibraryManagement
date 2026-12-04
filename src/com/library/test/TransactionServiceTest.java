
package com.library.test;

import com.library.exception.MemberNotFoundException;
import com.library.exception.TransactionNotFoundException;
import com.library.model.*;
import com.library.repo.*;
import com.library.service.*;

import java.time.LocalDate;
import java.util.List;

public class TransactionServiceTest {

    public static void main(String[] args) {

        BookRepo bookRepo = new BookRepo();
        MemberRepo memberRepo = new MemberRepo();
        TransactionRepo transactionRepo = new TransactionRepo();

        BookService bookService = new BookService(bookRepo, transactionRepo);
        MemberService memberService = new MemberService(memberRepo, transactionRepo);

        TransactionService transactionService =
                new TransactionService(
                        transactionRepo,
                        bookService,
                        memberService
                );
        Member m1 = new Member("101", "jack", "jack@gmail.com", "9030856454", LocalDate.now(), true);
        Book b1 = new Book(1,"java", "gorilla", "Programming", 5, 5);
        Book b2 = new Book(2,"Java Advanced", "gadget", "Programming", 5, 5);
        memberRepo.save(m1);
        bookRepo.save(b1);
        bookRepo.save(b2);
        Transaction t1 = transactionService.issueBook(1,"101");
        Transaction t2=transactionService.issueBook(2,"101");


        System.out.println(t1.getTransactionId());
        System.out.println(t2.getTransactionId());


    }
}
