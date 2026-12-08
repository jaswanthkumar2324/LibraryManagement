package com.library.repo;

import com.library.model.Member;

import java.util.List;

public interface MemberRepository {
    void save(Member member);
    Member findById(String memberId);
    boolean existsById(String memberId);
    List<Member> findAll();
    List<Member> findByName(String name);
    boolean deleteById(String memberId);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByEmailExceptMember(String email, String memberId);
    boolean existsByPhoneExceptMember(String phone, String memberId);
}
