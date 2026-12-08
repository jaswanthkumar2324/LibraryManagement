
package com.library.service;

import com.library.model.Member;

import com.library.repo.MemberRepository;
import com.library.repo.ActiveTransactionLookup;

import com.library.exception.MemberNotFoundException;
import com.library.repo.TransactionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class MemberService implements MemberOperations {

    private final MemberRepository memberRepo;
    private final ActiveTransactionLookup activeTransactions;
    private int nextMemberNumber = 1;

    public MemberService(MemberRepository memberRepo, ActiveTransactionLookup activeTransactions) {
        this.memberRepo = memberRepo;
        this.activeTransactions = activeTransactions;
    }

    public Member getMemberById(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        Member member = memberRepo.findById(memberId.trim());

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

    public Member registerMember(String name, String email, String phone) {
        if (nextMemberNumber <= 0) {
            throw new IllegalStateException("Member ID capacity has been exhausted.");
        }

        validateName(name);
        validateEmail(email);
        validatePhone(phone);

        email = email.trim().toLowerCase(Locale.ROOT);
        phone = phone.trim();

        if (memberRepo.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        if (memberRepo.existsByPhoneNumber(phone)) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        String memberId;

        do {
            memberId = String.format(
                    Locale.ROOT,
                    "MEM%03d",
                    nextMemberNumber++
            );
            if (nextMemberNumber <= 0 && memberRepo.existsById(memberId)) {
                throw new IllegalStateException("Member ID capacity has been exhausted.");
            }
        } while (memberRepo.existsById(memberId));

        Member member = new Member(
                memberId,
                name,
                email,
                phone,
                LocalDate.now(),
                true
        );

        memberRepo.save(member);

        return member;
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }

        if (!member.getMemberId().matches("MEM[0-9]{3,}")) {
            throw new IllegalArgumentException(
                    "Member ID must use the generated MEM### format."
            );
        }

        memberRepo.save(member);
    }

    public void updateMember(String id, String name, String email, String phone) {
        Member member = getMemberById(id);
        ensureActive(member);

        validateName(name);
        validateEmail(email);
        validatePhone(phone);

        String normalizedName = name.trim();
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String normalizedPhone = phone.trim();

        if (memberRepo.existsByEmailExceptMember(normalizedEmail, id)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        if (memberRepo.existsByPhoneExceptMember(normalizedPhone, id)) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        if (member.getName().equals(normalizedName)
                && member.getEmail().equals(normalizedEmail)
                && member.getPhoneNumber().equals(normalizedPhone)) {
            throw new IllegalArgumentException("No changes detected.");
        }

        member.updateDetails(normalizedName, normalizedEmail, normalizedPhone);
    }

    public void updateMemberName(String memberId, String name) {
        Member member = getMemberById(memberId);
        ensureActive(member);
        validateName(name);

        String normalizedName = name.trim();

        if (member.getName().equals(normalizedName)) {
            throw new IllegalArgumentException(
                    "Name is already the same. No changes made."
            );
        }

        member.changeName(normalizedName);
    }

    public void updateMemberEmail(String memberId, String email) {
        Member member = getMemberById(memberId);
        ensureActive(member);
        validateEmail(email);

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (member.getEmail().equals(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Email is already the same. No changes made."
            );
        }

        if (memberRepo.existsByEmailExceptMember(normalizedEmail, memberId)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        member.changeEmail(normalizedEmail);
    }

    public void updateMemberPhone(String memberId, String phone) {
        Member member = getMemberById(memberId);
        ensureActive(member);
        validatePhone(phone);

        String normalizedPhone = phone.trim();

        if (member.getPhoneNumber().equals(normalizedPhone)) {
            throw new IllegalArgumentException(
                    "Phone number is already the same. No changes made."
            );
        }

        if (memberRepo.existsByPhoneExceptMember(normalizedPhone, memberId)) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        member.changePhoneNumber(normalizedPhone);
    }

    public void deactivateMember(String memberId) {
        Member member = getMemberById(memberId);

        if (!member.isActive()) {
            throw new IllegalStateException("Member is already inactive.");
        }

        if (activeTransactions.hasActiveTransactionsForMember(member.getMemberId())) {
            throw new IllegalStateException(
                    "Cannot deactivate member with active transactions."
            );
        }

        member.deactivate();
    }

    public void activateMember(String memberId) {
        Member member = getMemberById(memberId);

        if (member.isActive()) {
            throw new IllegalStateException("Member is already active.");
        }

        member.activate();
    }

    public void deleteMember(String memberId) {
        Member member = getMemberById(memberId);

        if (activeTransactions.hasActiveTransactionsForMember(member.getMemberId())) {
            throw new IllegalStateException(
                    "Cannot delete a member with active transactions."
            );
        }

        if (!memberRepo.deleteById(member.getMemberId())) {
            throw new IllegalStateException("Unable to delete member.");
        }
    }

    public boolean isEmailRegistered(String email) {
        validateEmail(email);
        return memberRepo.existsByEmail(email.trim());
    }

    public boolean isPhoneRegistered(String phone) {
        validatePhone(phone);
        return memberRepo.existsByPhoneNumber(phone.trim());
    }

    public boolean isEmailRegisteredExceptMember(String email, String memberId) {
        validateEmail(email);
        getMemberById(memberId);

        return memberRepo.existsByEmailExceptMember(email.trim(), memberId);
    }

    public boolean isPhoneRegisteredExceptMember(String phone, String memberId) {
        validatePhone(phone);
        getMemberById(memberId);

        return memberRepo.existsByPhoneExceptMember(phone.trim(), memberId);
    }

    public void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
    }

    private void validateEmail(String email) {
        if (email == null ||
                !email.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
    }

    private void validatePhone(String phone) {
        if (phone == null ||
                !phone.trim().matches("[6-9][0-9]{9}")) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
    }

    private void ensureActive(Member member) {
        if (!member.isActive()) {
            throw new IllegalStateException(
                    "Inactive members cannot be updated."
            );
        }
    }
}
