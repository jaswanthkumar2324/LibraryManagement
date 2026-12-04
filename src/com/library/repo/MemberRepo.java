package com.library.repo;

import com.library.model.Member;

import java.util.ArrayList;
import java.util.List;

public class MemberRepo {
    private ArrayList<Member> members = new ArrayList<>();

    public void save(Member member) {
        if(member == null) {
            throw new IllegalArgumentException("Member cannot be empty");
        }
        members.add(member);
    }

    public Member findById(String memberId) {
        if(memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member not found");
        }
        for(Member member : members) {
            if(member.getMemberId().equals(memberId)) {
                return member;
            }
        }
        return null;
    }

    public boolean existsById(String memberId) {
        return findById(memberId) != null;
    }

    public List<Member> findAll() {
        return new ArrayList<>(members);
    }

    public List<Member> findByName(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be empty");
        }
        List<Member> res = new ArrayList<>();
        for(Member member : members) {
            if(member.getName().toLowerCase().contains(name.trim().toLowerCase())) {
                res.add(member);
            }
        }
        return res;
    }

    public boolean deleteById(String memberId) {
        if(memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member not found");
        }
        return members.removeIf(
                member -> member.getMemberId().equals(memberId)
        );
    }

    public boolean existsByEmail(String email) {
        return members.stream()
                .anyMatch(member -> member.getEmail().equalsIgnoreCase(email));
    }

    public boolean existsByPhoneNumber(String phoneNumber) {
        return members.stream()
                .anyMatch(member -> member.getPhoneNumber().equals(phoneNumber));
    }

    public boolean existsByEmailExceptMember(String email, String memberId) {
        return members.stream()
                .anyMatch(member ->
                        member.getEmail().equalsIgnoreCase(email)
                                && !member.getMemberId().equals(memberId));
    }

    public boolean existsByPhoneExceptMember(String phone, String memberId) {
        return members.stream()
                .anyMatch(member ->
                        member.getPhoneNumber().equals(phone)
                                && !member.getMemberId().equals(memberId));
    }

}
