package com.library.repo;

public interface ActiveTransactionLookup {
    boolean hasActiveTransactionsForBook(int bookId);
    boolean hasActiveTransactionsForMember(String memberId);
}
