//package com.library.test;
//
//import com.library.exception.MemberNotFoundException;
//import com.library.model.Book;
//import com.library.model.Member;
//import com.library.model.Transaction;
//import com.library.repo.BookRepo;
//import com.library.repo.MemberRepo;
//import com.library.repo.TransactionRepo;
//import com.library.service.BookService;
//import com.library.service.MemberService;
//import com.library.service.TransactionService;
//
//import java.time.LocalDate;
//import java.util.List;
//
//public class MemberServiceTest {
//    public static void main(String[] args) {
//        MemberRepo repo = new MemberRepo();
//        TransactionRepo transactionRepo = new TransactionRepo();
//        MemberService service  = new MemberService(repo,transactionRepo);
//
//
//        Book b1 = new Book(1, "java" ,"gorilla", "programming",5, 5);
//        BookRepo bookRepo = new BookRepo();
//        BookService bs = new BookService(bookRepo, transactionRepo);
//        bs.addBook(b1);
//        TransactionService trans = new TransactionService(transactionRepo, new BookService(bookRepo, transactionRepo), new MemberService(repo, transactionRepo));
//
//        Member m4 = service.registerMember(
//                "Rahul", "rahul@gmail.com", "9876543210"
//        );
//
//        Member m5 = service.registerMember(
//                "Arjun", "arjun@gmail.com", "9876543211"
//        );
//
//        Member m6 = service.registerMember(
//                "Kiran", "kiran@gmail.com", "9876543212"
//        );
//
//        System.out.println(m4.getMemberId());
//        System.out.println(m5.getMemberId());
//        System.out.println(m6.getMemberId());
//
//    }
//}
