package com.library.test;

import com.library.app.Main;
import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.TransactionNotFoundException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;
import com.library.model.TransactionStatus;
import com.library.repo.BookRepo;
import com.library.repo.MemberRepo;
import com.library.repo.TransactionRepo;
import com.library.service.BookService;
import com.library.service.MemberService;
import com.library.service.TransactionService;
import com.library.ui.ConsoleUI;
import com.library.ui.BookMenu;
import com.library.ui.MemberMenu;
import com.library.ui.TransactionMenu;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Scanner;

/** Dependency-free regression tests. Run with: java -cp out com.library.test.LibraryTestSuite */
public final class LibraryTestSuite {
    private static int passed;

    public static void main(String[] args) throws Exception {
        testModels();
        testRepositories();
        testServices();
        testUiAndApplication();
        System.out.println("PASS: " + passed + " assertions");
    }

    private static void testModels() {
        Book book = new Book(1, "Java", "Author", "Programming", 2, 2);
        book.updateDetails(" Java 17 ", "New Author", "Software");
        equal("Java 17", book.getTitle(), "book details update trims title");
        book.issueCopy();
        equal(1, book.getAvailableCopies(), "issuing a copy decrements inventory");
        expect(IllegalArgumentException.class,
                () -> book.updateDetails("", "Author", "Category"), "invalid book update");

        Member member = member("MEM001", true);
        member.changeEmail("READER@EXAMPLE.COM");
        equal("reader@example.com", member.getEmail(), "member email is normalized");
        member.deactivate();
        check(!member.isActive(), "member deactivation");
        member.activate();
        check(member.isActive(), "member activation");
        expect(IllegalArgumentException.class,
                () -> member.changeEmail("invalid"), "invalid member email");

        Transaction transaction = new Transaction(1, book, member,
                LocalDate.now().minusDays(20), LocalDate.now().minusDays(6));
        equal(30L, transaction.calculateFine(), "overdue fine calculation");
        transaction.markReturned(LocalDate.now());
        equal(TransactionStatus.RETURNED, transaction.getStatus(), "return changes status");
        expect(IllegalStateException.class,
                () -> transaction.markReturned(LocalDate.now()), "cannot return twice");
    }

    private static void testRepositories() {
        BookRepo books = new BookRepo();
        Book book = new Book(1, "Clean Code", "Robert Martin", "Software", 2, 2);
        books.save(book);
        equal(book, books.findById(1), "book lookup by ID");
        equal(1, books.findByTitle("clean").size(), "case-insensitive book search");
        expect(IllegalArgumentException.class, () -> books.save(book), "duplicate book ID");
        check(books.deleteById(1), "book delete succeeds");
        check(!books.deleteById(1), "missing book delete reports false");

        MemberRepo members = new MemberRepo();
        Member member = member("MEM001", true);
        members.save(member);
        check(members.existsById("mem001"), "member ID lookup ignores case");
        check(members.existsByEmail("reader@example.com"), "member email lookup");
        equal(1, members.findByName("reader").size(), "member name search");
        expect(IllegalArgumentException.class,
                () -> members.save(member("MEM002", true)), "duplicate member email");

        TransactionRepo transactions = new TransactionRepo();
        Book loanBook = new Book(1, "Algorithms", "Author", "CS", 1, 1);
        Transaction loan = new Transaction(1, loanBook, member, LocalDate.now(),
                LocalDate.now().plusDays(14));
        transactions.save(loan);
        equal(1, transactions.findByMemberId("MEM001").size(), "transactions by member");
        equal(1, transactions.findByBookId(1).size(), "transactions by book");
        check(transactions.hasActiveTransactionsForBook(1), "active transaction lookup by book");
        check(transactions.hasActiveTransactionsForMember("MEM001"), "active transaction lookup by member");
        loan.markReturned(LocalDate.now());
        check(!transactions.hasActiveTransactionsForBook(1), "returned loan is no longer active");
        expect(IllegalArgumentException.class, () -> transactions.save(null), "null transaction rejected");
    }

    private static void testServices() {
        BookRepo books = new BookRepo();
        MemberRepo members = new MemberRepo();
        TransactionRepo transactions = new TransactionRepo();
        BookService bookService = new BookService(books, transactions);
        MemberService memberService = new MemberService(members, transactions);
        TransactionService transactionService = new TransactionService(transactions, books, members);

        Book book = bookService.addBook("Distributed Systems", "Author", "CS", 2);
        equal(1, book.getId(), "book IDs start at one");
        bookService.updateBook(book.getId(), "Distributed Systems 2", "Author", "CS");
        equal("Distributed Systems 2", book.getTitle(), "book service updates book");
        expect(BookNotFoundException.class, () -> bookService.getBookById(999), "unknown book exception");

        Member member = memberService.registerMember("Reader", "reader@example.com", "9876543210");
        equal("MEM001", member.getMemberId(), "member service generates member ID");
        expect(IllegalArgumentException.class,
                () -> memberService.registerMember("Other", "reader@example.com", "9876543211"),
                "duplicate member email rejected");

        Transaction first = transactionService.issueBook(book.getId(), member.getMemberId().toLowerCase(Locale.ROOT));
        equal(1, book.getAvailableCopies(), "issue decrements available copies");
        equal(LocalDate.now().plusDays(14), first.getDueDate(), "issue due date is 14 days later");
        expect(IllegalStateException.class,
                () -> transactionService.issueBook(book.getId(), member.getMemberId()),
                "member cannot borrow same book twice at once");
        expect(IllegalStateException.class,
                () -> bookService.deleteBook(book.getId()), "book with active loan cannot be deleted");
        expect(IllegalStateException.class,
                () -> memberService.deactivateMember(member.getMemberId()), "member with active loan cannot be deactivated");

        Transaction returned = transactionService.returnBook(first.getTransactionId());
        equal(TransactionStatus.RETURNED, returned.getStatus(), "service returns transaction");
        equal(2, book.getAvailableCopies(), "return restores inventory");
        equal(0L, transactionService.getFine(first.getTransactionId()), "on-time fine is zero");
        expect(IllegalStateException.class,
                () -> transactionService.returnBook(first.getTransactionId()), "cannot return same loan twice");

        memberService.deactivateMember(member.getMemberId());
        expect(IllegalStateException.class,
                () -> transactionService.issueBook(book.getId(), member.getMemberId()), "inactive member cannot borrow");
        expect(MemberNotFoundException.class,
                () -> transactionService.issueBook(book.getId(), "MISSING"), "unknown member exception");
        expect(TransactionNotFoundException.class,
                () -> transactionService.getFine(999), "unknown transaction exception");

        memberService.activateMember(member.getMemberId());
        bookService.deleteBook(book.getId());
        check(books.findById(book.getId()) == null, "book can be deleted after return");
        memberService.deleteMember(member.getMemberId());
        check(members.findById(member.getMemberId()) == null, "member can be deleted after return");
    }

    private static void testUiAndApplication() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        java.io.InputStream originalIn = System.in;
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            ConsoleUI.printHeader("TEST HEADER");
            check(output.toString(StandardCharsets.UTF_8).contains("TEST HEADER"), "console header output");

            output.reset();
            BookRepo books = new BookRepo();
            MemberRepo members = new MemberRepo();
            TransactionRepo transactions = new TransactionRepo();
            BookService bookService = new BookService(books, transactions);
            MemberService memberService = new MemberService(members, transactions);
            TransactionService transactionService = new TransactionService(transactions, books, members);
            new BookMenu(new Scanner("2\n\n0\n"), bookService).showMenu();
            new MemberMenu(new Scanner("2\n\n0\n"), memberService).showMenu();
            new TransactionMenu(new Scanner("3\n\n0\n"), transactionService, bookService, memberService).showMenu();
            String menus = output.toString(StandardCharsets.UTF_8);
            check(menus.contains("BOOK MANAGEMENT"), "book menu renders and exits");
            check(menus.contains("MEMBER MANAGEMENT"), "member menu renders and exits");
            check(menus.contains("TRANSACTION MANAGEMENT"), "transaction menu renders and exits");
            check(menus.contains("No books available"), "book option result stays visible");
            check(menus.contains("No members registered"), "member option result stays visible");
            check(menus.contains("No transactions found"), "transaction option result stays visible");
            check(menus.contains("Press Enter to continue"), "menus pause before clearing results");

            output.reset();
            System.setIn(new ByteArrayInputStream("1\n0\n0\n".getBytes(StandardCharsets.UTF_8)));
            Main.main(new String[0]);
            check(output.toString(StandardCharsets.UTF_8).contains("Thank you"), "application exits through main menu");
            check(output.toString(StandardCharsets.UTF_8).contains("BOOK MANAGEMENT"), "main menu opens selected module");
        } finally {
            System.setOut(originalOut);
            System.setIn(originalIn);
        }
    }

    private static Member member(String id, boolean active) {
        return new Member(id, "Reader", "reader@example.com", "9876543210", LocalDate.now(), active);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }

    private static void equal(Object expected, Object actual, String message) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(message + ": expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
    }

    private static void expect(Class<? extends Throwable> type, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (type.isInstance(actual)) {
                passed++;
                return;
            }
            throw new AssertionError(message + ": expected " + type.getSimpleName()
                    + " but got " + actual, actual);
        }
        throw new AssertionError(message + ": expected " + type.getSimpleName());
    }
}
