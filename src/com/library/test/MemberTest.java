package com.library.test;

import com.library.model.Member;

import java.time.LocalDate;

public class MemberTest {
    public static void main(String[] args) {
        Member m1 = new Member("100" , "jack", "jas@gmail.com", "9030856454", LocalDate.of(2026,12,1), true);
        try {
            m1.changeEmail("invalid-email");
            System.out.println("Test Failed");
        } catch (IllegalArgumentException e) {
            System.out.println("Test Passed: " + e.getMessage());
        }
        System.out.println(m1.getEmail());

    }
}
