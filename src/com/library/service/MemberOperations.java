package com.library.service;

import com.library.model.Member;
import java.util.List;

public interface MemberOperations {
    Member getMemberById(String memberId);
    List<Member> getAllMembers();
    List<Member> searchByName(String name);
    Member registerMember(String name, String email, String phone);
    void updateMemberName(String memberId, String name);
    void updateMemberEmail(String memberId, String email);
    void updateMemberPhone(String memberId, String phone);
    void deactivateMember(String memberId);
    void activateMember(String memberId);
    void deleteMember(String memberId);
    boolean isEmailRegistered(String email);
    boolean isPhoneRegistered(String phone);
    void validateName(String name);
}
