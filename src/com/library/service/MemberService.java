package com.library.service;

import com.library.model.Member;
import com.library.repo.MemberRepo;
import com.library.repo.TransactionRepo;

import java.util.List;

import com.library.exception.MemberNotFoundException;

import java.time.LocalDate;
import java.util.Locale;

public class MemberService {
    private final MemberRepo memberRepo;
    private final TransactionRepo transactionRepo;
    private int nextMemberNumber = 1;

    public MemberService(MemberRepo memberRepo, TransactionRepo transactionRepo) {
        this.memberRepo = memberRepo;
        this.transactionRepo = transactionRepo;
    }
    public void registerMember(Member member) {
        if(member == null) {
            throw new IllegalArgumentException("Member cannot be Empty");
        }
        if(memberRepo.existsById(member.getMemberId())){
            throw new IllegalArgumentException("A Member Already existed to this Id");
        }
        memberRepo.save(member);
    }

    public Member getMemberById(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Id cannot be empty");
        }

        Member member = memberRepo.findById(memberId);

        if (member == null) {
            throw new MemberNotFoundException(
                    "Member not found with ID: " + memberId
            );
        }

        return member;
    }

    public List<Member> getAllMembers() {
        return memberRepo.findAll();
    }

    public List<Member> searchByName(String name) {
        validateName(name);
        return memberRepo.findByName(name);
    }

    public void updateMember(String id, String name, String email, String phone) {
        Member member = getMemberById(id);

        if (!member.isActive()) {
            throw new IllegalStateException("Cannot update an inactive member");
        }

        validateName(name);

        if (email == null) {
            throw new IllegalArgumentException("Invalid Email");
        }

        if (phone == null) {
            throw new IllegalArgumentException("Invalid Phone Number");
        }

        name = name.trim();
        email = email.trim();
        phone = phone.trim();

        if (memberRepo.existsByEmailExceptMember(email, id)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        if (memberRepo.existsByPhoneExceptMember(phone, id)) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid Email");
        }

        if (!phone.matches("[6-9][0-9]{9}")) {
            throw new IllegalArgumentException("Invalid Phone Number");
        }

        member.setName(name);
        member.setEmail(email);
        member.setPhoneNumber(phone);
    }

    public void updateMemberName(String memberId, String name) {
        Member member = getMemberById(memberId);

        if (!member.isActive()) {
            throw new IllegalStateException("Inactive members cannot be updated.");
        }

        if (member.getName().equals(name.trim())) {
            throw new IllegalArgumentException("Name is already the same. No changes made.");
        }

        member.setName(name);
    }

    public void updateMemberEmail(String memberId, String email) {
        Member member = getMemberById(memberId);

        if (!member.isActive()) {
            throw new IllegalStateException("Inactive members cannot be updated.");
        }

        email = email.trim();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (member.getEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already the same. No changes made.");
        }

        if (memberRepo.existsByEmailExceptMember(email, memberId)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        member.setEmail(email);
    }

    public void updateMemberPhone(String memberId, String phone) {
        Member member = getMemberById(memberId);

        if (!member.isActive()) {
            throw new IllegalStateException("Inactive members cannot be updated.");
        }

        phone = phone.trim();

        if (!phone.matches("[6-9][0-9]{9}")) {
            throw new IllegalArgumentException("Invalid phone number.");
        }

        if (member.getPhoneNumber().equals(phone)) {
            throw new IllegalArgumentException("Phone number is already the same. No changes made.");
        }

        if (memberRepo.existsByPhoneExceptMember(phone, memberId)) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        member.setPhoneNumber(phone);
    }

    public void deactivateMember(String memberId) {
        Member member = getMemberById(memberId);

        if (!member.isActive()) {
            throw new IllegalStateException("Member is already inactive.");
        }

        if (!transactionRepo.findActiveByMemberId(memberId).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot deactivate member with active transactions."
            );
        }

        member.setActive(false);
    }

    public void activateMember(String memberId) {
        Member member = getMemberById(memberId);

        if (member.isActive()) {
            throw new IllegalStateException("Member is already active.");
        }

        member.setActive(true);
    }

    public void deleteMember(String id) {
        getMemberById(id);

        if (!transactionRepo.findActiveByMemberId(id).isEmpty()) {
            throw new IllegalStateException("Cannot delete a member with active transactions");
        }

        if (!memberRepo.deleteById(id)) {
            throw new IllegalStateException("Unable to delete member");
        }
    }


    public void validateName(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
    }

    public Member registerMember(String name, String email, String phone) {
        String memberId = String.format(Locale.ROOT, "MEM%03d", nextMemberNumber);

        if (memberRepo.existsByEmail(email.trim())) {
            throw new IllegalArgumentException("Email already registered.");
        }

        if (memberRepo.existsByPhoneNumber(phone.trim())) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        Member member = new Member(
                memberId,
                name,
                email,
                phone,
                LocalDate.now(),
                true
        );

        memberRepo.save(member);
        nextMemberNumber++;

        return member;
    }

    public boolean isEmailRegistered(String email) {
        return memberRepo.existsByEmail(email);
    }

    public boolean isPhoneRegistered(String phone) {
        return memberRepo.existsByPhoneNumber(phone);
    }

    public boolean isEmailRegisteredExceptMember(String email, String memberId) {
        return memberRepo.existsByEmailExceptMember(email, memberId);
    }

    public boolean isPhoneRegisteredExceptMember(String phone, String memberId) {
        return memberRepo.existsByPhoneExceptMember(phone, memberId);
    }
}
