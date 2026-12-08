
package com.library.repo;

import com.library.model.Member;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MemberRepo implements MemberRepository{

    private final List<Member> members = new ArrayList<>();

    public void save(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }

        if (existsById(member.getMemberId())) {
            throw new IllegalArgumentException("Member ID already exists.");
        }

        if (existsByEmail(member.getEmail())) {
            throw new IllegalArgumentException("Email already registered.");
        }

        if (existsByPhoneNumber(member.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        members.add(member);
    }

    public Member findById(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        String id = memberId.trim();

        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(id)) {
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
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        String searchName = name.trim().toLowerCase(Locale.ROOT);
        List<Member> result = new ArrayList<>();

        for (Member member : members) {
            if (member.getName().toLowerCase(Locale.ROOT)
                    .contains(searchName)) {
                result.add(member);
            }
        }

        return result;
    }

    public boolean deleteById(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        String id = memberId.trim();

        return members.removeIf(
                member -> member.getMemberId().equalsIgnoreCase(id)
        );
    }

    public boolean existsByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        return members.stream()
                .anyMatch(member ->
                        member.getEmail().equals(normalizedEmail));
    }

    public boolean existsByPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        String phone = phoneNumber.trim();

        return members.stream()
                .anyMatch(member ->
                        member.getPhoneNumber().equals(phone));
    }

    public boolean existsByEmailExceptMember(String email, String memberId) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String id = memberId.trim();

        return members.stream()
                .anyMatch(member ->
                        member.getEmail().equals(normalizedEmail)
                                && !member.getMemberId().equalsIgnoreCase(id));
    }

    public boolean existsByPhoneExceptMember(String phone, String memberId) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        String normalizedPhone = phone.trim();
        String id = memberId.trim();

        return members.stream()
                .anyMatch(member ->
                        member.getPhoneNumber().equals(normalizedPhone)
                                && !member.getMemberId().equalsIgnoreCase(id));
    }
}
