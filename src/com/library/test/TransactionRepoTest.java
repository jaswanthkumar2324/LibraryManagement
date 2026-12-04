
package com.library.test;

import com.library.model.*;
import com.library.repo.TransactionRepo;

import java.time.LocalDate;

public class TransactionRepoTest {

    public static void main(String[] args) {

        TransactionRepo repo = new TransactionRepo();

        // Create test objects
        Book book = new Book(
                1, "Java Programming", "James Gosling",
                "Programming", 5, 5
        );

        Member member = new Member(
                "101", "Jack", "jack@gmail.com",
                "9030856454", LocalDate.now(), true
        );

        Transaction t1 = new Transaction(
                1, book, member,
                LocalDate.now(), LocalDate.now().plusDays(14)
        );

        // We will add tests here

        repo.save(t1);

        System.out.println(repo.findById(1));
        System.out.println(repo.existsById(1));
        System.out.println(repo.existsById(999));
        System.out.println(repo.findAll().size());


        Transaction t2 = new Transaction(
                2, book, member,
                LocalDate.now(), LocalDate.now().plusDays(14)
        );

        repo.save(t2);



        System.out.println("Member transactions: "
                + repo.findByMemberId("101").size());

        System.out.println("Book transactions: "
                + repo.findByBookId(1).size());

        System.out.println("Unknown member: "
                + repo.findByMemberId("999").size());

        System.out.println("Unknown book: "
                + repo.findByBookId(999).size());


        System.out.println("Active member transactions: "
                + repo.findActiveByMemberId("101").size());

        System.out.println("Active book transactions: "
                + repo.findActiveByBookId(1).size());


        t1.markReturned(LocalDate.now());

        System.out.println("Active member transactions after return: "
                + repo.findActiveByMemberId("101").size());

        System.out.println("Active book transactions after return: "
                + repo.findActiveByBookId(1).size());

        try {
            Transaction duplicate = new Transaction(
                    1, book, member,
                    LocalDate.now(), LocalDate.now().plusDays(14)
            );

            repo.save(duplicate);
            System.out.println("Test Failed");
        } catch (IllegalArgumentException e) {
            System.out.println("Test Passed: " + e.getMessage());
        }


        try {
            repo.save(null);
            System.out.println("Test Failed");
        } catch (IllegalArgumentException e) {
            System.out.println("Test Passed: " + e.getMessage());
        }

    }
}
