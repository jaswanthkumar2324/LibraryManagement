package com.library.test;

import com.library.model.Member;
import com.library.repo.BookRepo;
import com.library.repo.MemberRepo;
import com.library.repo.TransactionRepo;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.service.TransactionService;

public class TransactionCaseSensitivityTest {

    public static void main(String[] args) {
        BookRepo bookRepo = new BookRepo();
        MemberRepo memberRepo = new MemberRepo();
        TransactionRepo transactionRepo = new TransactionRepo();

        BookService bookService = new BookService(bookRepo, transactionRepo);
        MemberService memberService = new MemberService(memberRepo, transactionRepo);
        TransactionService transactionService = new TransactionService(
                transactionRepo, bookService, memberService);

        memberService.registerMember(
                "Reader", "reader@example.com", "9876543210");

        for (int i = 1; i <= 4; i++) {
            bookService.addBook("Book " + i, "Author", "Category", 1);
        }

        transactionService.issueBook(1, "MEM001");
        assertRejected(() -> transactionService.issueBook(1, "mem001"),
                "case-insensitive duplicate borrowing");

        if (transactionRepo.findActiveByMemberId("mEm001").size() != 1) {
            throw new AssertionError("Case-insensitive active transaction lookup failed.");
        }

        transactionService.issueBook(2, "mem001");
        transactionService.issueBook(3, "MeM001");
        assertRejected(() -> transactionService.issueBook(4, "MEM001"),
                "three active transaction limit");

        if (transactionRepo.findActiveByMemberId("MEM001").size() != 3) {
            throw new AssertionError("Member active transaction count is incorrect.");
        }

        System.out.println("PASS: mixed-case IDs preserve duplicate and three-loan limits.");
    }

    private static void assertRejected(Runnable action, String behavior) {
        try {
            action.run();
        } catch (IllegalStateException expected) {
            return;
        }

        throw new AssertionError("Expected rejection for " + behavior + ".");
    }
}
