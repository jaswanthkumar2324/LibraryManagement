package com.library.ui;

import com.library.service.TransactionService;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.model.Transaction;
import com.library.exception.TransactionNotFoundException;
import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;

import java.util.List;
import java.util.Scanner;

public class TransactionMenu {

    private final Scanner scanner;
    private final TransactionService transactionService;
    private final BookService bookService;
    private final MemberService memberService;

    public TransactionMenu(
            Scanner scanner,
            TransactionService transactionService,
            BookService bookService,
            MemberService memberService) {

        this.scanner = scanner;
        this.transactionService = transactionService;
        this.bookService = bookService;
        this.memberService = memberService;
    }
}