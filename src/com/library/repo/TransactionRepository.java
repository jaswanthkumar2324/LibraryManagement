package com.library.repo;

import com.library.model.Transaction;

import java.util.List;

public interface TransactionRepository extends ActiveTransactionLookup {
    void save(Transaction transaction);
    Transaction findById(int id);
    boolean existsById(int id);
    List<Transaction> findAll();
    List<Transaction> findByMemberId(String mid);
    List<Transaction> findByBookId(int bookId);
    List<Transaction> findActiveByMemberId(String memberId);
    List<Transaction> findActiveByBookId(int bookId);
}
