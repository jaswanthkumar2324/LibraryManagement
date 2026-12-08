package com.library.repo;

import com.library.model.Transaction;
import com.library.model.TransactionStatus;

import java.util.ArrayList;

import java.util.List;

public class TransactionRepo implements TransactionRepository{

    private List<Transaction> transactions = new ArrayList<>();

    public void save(Transaction transaction) {
        if(transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }

        if(existsById(transaction.getTransactionId())) {
            throw new IllegalArgumentException("Transaction ID already exists");
        }
        transactions.add(transaction);
    }

    public Transaction findById(int id) {
        if(id <= 0) {
            throw new IllegalArgumentException("Transaction Id must be Positive");
        }
        for(Transaction transaction : transactions) {
            if(transaction.getTransactionId() == id) {
                return transaction;
            }
        }
        return null;
    }

    public boolean existsById(int id) {
        return findById(id) != null;
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    public List<Transaction> findByMemberId(String mid) {
        if (mid == null || mid.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        String id = mid.trim();
        ArrayList<Transaction> tran = new ArrayList<>();
        for(Transaction trans : transactions) {
            if(trans.getMember().getMemberId().equalsIgnoreCase(id)) {
               tran.add(trans);
            }
        }
        return tran;
    }

    public List<Transaction> findByBookId(int bookId) {
        if(bookId <=0) {
            throw new IllegalArgumentException("Book Id must be Positive");
        }
        ArrayList<Transaction> tran = new ArrayList<>();
        for(Transaction trans : transactions) {
            if(trans.getBook().getId() == bookId){
                tran.add(trans);
            }
        }
        return tran;
    }

    public List<Transaction> findActiveByMemberId(String memberId) {

        ArrayList<Transaction> tran = new ArrayList<>();
        if(memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Id cannot be Empty");
        }
        String mId = memberId.trim();
        for(Transaction trans : transactions) {
            if(trans.getStatus() == TransactionStatus.ISSUED) {
                if(trans.getMember().getMemberId().equalsIgnoreCase(mId)) {
                    tran.add(trans);
                }
            }
        }
        return tran;
    }


    public List<Transaction> findActiveByBookId(int bookId) {
        ArrayList<Transaction> tran = new ArrayList<>();

        if(bookId <= 0) {
            throw new IllegalArgumentException("Book Id must be Positive");
        }
        for(Transaction trans : transactions) {
            if(trans.getStatus() == TransactionStatus.ISSUED) {
                if(trans.getBook().getId() == bookId) {
                    tran.add(trans);
                }
            }
        }
        return tran;
    }

    @Override
    public boolean hasActiveTransactionsForBook(int bookId) {
        return !findActiveByBookId(bookId).isEmpty();
    }

    @Override
    public boolean hasActiveTransactionsForMember(String memberId) {
        return !findActiveByMemberId(memberId).isEmpty();
    }
 }
