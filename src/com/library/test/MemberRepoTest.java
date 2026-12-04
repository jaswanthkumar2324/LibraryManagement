package com.library.test;

import com.library.model.Member;
import com.library.repo.MemberRepo;

import java.time.LocalDate;
import java.util.List;

public class MemberRepoTest {
    public static void main(String[] args) {
        MemberRepo obj = new MemberRepo();
        Member m1 = new Member("100", "jaswanth", "jaswanth@gmail.com", "9030856454", LocalDate.of(2026, 12, 1),true);
        Member m2 = new Member("101", "jack", "jack@gmail.com", "9398716467", LocalDate.of(2026, 12, 1),true);

        obj.save(m1);
        obj.save(m2);


//        System.out.println(obj.existsById("100"));
    }
    
}
