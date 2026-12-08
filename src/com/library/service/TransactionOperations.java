package com.library.service;

import com.library.model.Transaction;
import java.util.List;

public interface TransactionOperations {
    Transaction issueBook(int bookId, String memberId);
    Transaction returnBook(int transactionId);
    long getFine(int transactionId);
    List<Transaction> getAllTransactions();
    List<Transaction> getTransactionsByMember(String memberId);
    List<Transaction> getTransactionsByBook(int bookId);
    List<Transaction> getActiveTransactions();
    List<Transaction> getOverdueTransactions();
}
