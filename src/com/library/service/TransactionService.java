
package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;
import com.library.model.TransactionStatus;
import com.library.repo.TransactionRepo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.library.exception.TransactionNotFoundException;

public class TransactionService {

    private final TransactionRepo transactionRepo;
    private final BookService bookService;
    private final MemberService memberService;
    private int nextTransactionId = 1;

    public TransactionService(
            TransactionRepo transactionRepo,
            BookService bookService,
            MemberService memberService) {

        this.transactionRepo = transactionRepo;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public Transaction issueBook(int bookId, String memberId) {



        if (nextTransactionId <= 0) {
            throw new IllegalStateException("Transaction ID capacity has been exhausted.");
        }

        Member member = memberService.getMemberById(memberId);

        if (!member.isActive()) {
            throw new IllegalStateException("Member is inactive");
        }

        Book book = bookService.getBookById(bookId);

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available");
        }

        String canonicalMemberId = member.getMemberId();

        boolean alreadyIssued = transactionRepo.findActiveByMemberId(canonicalMemberId)
                .stream()
                .anyMatch(transaction -> transaction.getBook().getId() == bookId);

        if (alreadyIssued) {
            throw new IllegalStateException(
                    "This member has already borrowed this book and must return it first."
            );
        }

        long activeBookCount = transactionRepo.findActiveByMemberId(canonicalMemberId).size();

        if (activeBookCount >= 3) {
            throw new IllegalStateException(
                    "Borrowing limit reached. A member can have a maximum of 3 active books."
            );
        }

        book.issueCopy();

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(14);

        Transaction transaction = new Transaction(
                nextTransactionId,
                book,
                member,
                issueDate,
                dueDate
        );

        try {
            transactionRepo.save(transaction);
            nextTransactionId++;
        } catch (RuntimeException e) {
            book.returnCopy();
            throw e;
        }

        return transaction;
    }

    public Transaction returnBook(int transactionId) {
        if(transactionId <= 0) {
            throw new IllegalArgumentException("Invalid Transaction ID");
        }


        Transaction transaction = transactionRepo.findById(transactionId);

        if(transaction == null) {
            throw new TransactionNotFoundException(
                    "Transaction not found with ID: " + transactionId
            );
        }


        if(transaction.getStatus() == TransactionStatus.RETURNED) {
            throw new IllegalStateException("Book already Returned");
        }

        Book book = transaction.getBook();
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new IllegalStateException(
                    "Cannot return this transaction because book inventory is already fully available."
            );
        }

        transaction.markReturned(LocalDate.now());
        book.returnCopy();



        return transaction;
    }


    public long getFine(int transactionId) {
        if (transactionId <= 0) {
            throw new IllegalArgumentException("Invalid Transaction ID");
        }

        Transaction transaction = transactionRepo.findById(transactionId);

        if (transaction == null) {
            throw new TransactionNotFoundException(
                    "Transaction not found with ID: " + transactionId
            );
        }

        return transaction.calculateFine();
    }


    public List<Transaction> getAllTransactions() {
        return transactionRepo.findAll();
    }

    public List<Transaction> getTransactionsByMember(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }
        return transactionRepo.findByMemberId(memberId);
    }

    public List<Transaction> getTransactionsByBook(int bookId) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Book ID must be positive.");
        }
        return transactionRepo.findByBookId(bookId);
    }

    public List<Transaction> getActiveTransactionsByMember(String memberId) {
        memberService.getMemberById(memberId);
        return transactionRepo.findActiveByMemberId(memberId);
    }

    public List<Transaction> getOverdueTransactions() {
        List<Transaction> overdueTransactions = new ArrayList<>();

        for (Transaction transaction : transactionRepo.findAll()) {
            if (transaction.getStatus() == TransactionStatus.ISSUED
                    && LocalDate.now().isAfter(transaction.getDueDate())) {
                overdueTransactions.add(transaction);
            }
        }

        return overdueTransactions;
    }

    public List<Transaction> getActiveTransactions() {
        List<Transaction> activeTransactions = new ArrayList<>();

        for (Transaction transaction : transactionRepo.findAll()) {
            if (transaction.getStatus() == TransactionStatus.ISSUED) {
                activeTransactions.add(transaction);
            }
        }

        return activeTransactions;
    }
}
