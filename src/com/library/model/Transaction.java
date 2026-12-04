package com.library.model;

import java.time.LocalDate;

public class Transaction {
    private final int transactionId;
    private final Book book;
    private final Member member;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private TransactionStatus status;

    public Transaction(int transactionId, Book book, Member member, LocalDate issueDate, LocalDate dueDate) {

        if (transactionId <= 0) {
            throw new IllegalArgumentException("Invalid Transaction ID");
        }

        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }

        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }

        if (issueDate == null || dueDate == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }

        if (issueDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Issue date cannot be in the future");
        }

        if (dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be before issue date");
        }

        this.transactionId = transactionId;
        this.book = book;
        this.member = member;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.status = TransactionStatus.ISSUED;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public TransactionStatus getStatus() {
        return status;
    }



    public void markReturned(LocalDate returnDate) {

        if (this.status == TransactionStatus.RETURNED) {
            throw new IllegalStateException("Book already returned");
        }

        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null");
        }

        if (returnDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Return date cannot be before issue date");
        }

        if (returnDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Return date cannot be in the future");
        }

        this.returnDate = returnDate;
        this.status = TransactionStatus.RETURNED;
    }


    public long calculateFine() {
        LocalDate fineDate = status == TransactionStatus.RETURNED
                ? returnDate
                : LocalDate.now();

        if (fineDate == null) {
            return 0;
        }

        long overdueDays = java.time.temporal.ChronoUnit.DAYS.between(
                dueDate, fineDate
        );

        return Math.max(0, overdueDays) * 5;
    }


    @Override
    public String toString() {
        return "Transaction ID: " + transactionId +
                "\nBook: " + book.getTitle() +
                "\nMember: " + member.getName() +
                "\nIssue Date: " + issueDate +
                "\nDue Date: " + dueDate +
                "\nReturn Date: " + returnDate +
                "\nStatus: " + status +
                "\nFine: ₹" + calculateFine();
    }

}
