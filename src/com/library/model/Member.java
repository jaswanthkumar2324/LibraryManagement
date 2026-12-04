package com.library.model;

import java.time.LocalDate;

public class Member {
    private final String memberId;
    private String name;
    private String email;
    private String phoneNumber;
    private final LocalDate registrationDate;
    private boolean active;

    public Member(String memberId, String name, String email, String phoneNumber, LocalDate registrationDate, boolean active) {
        if(memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member Id cannot be empty");
        }
        validateName(name);
        validateEmail(email);
        validatePhoneNumber(phoneNumber);
        validateRegistrationDate(registrationDate);

        this.memberId = memberId.trim();
        this.name = name.trim();
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
        this.registrationDate = registrationDate;
        this.active = active;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Invalid Email");
        }

        email = email.trim();
        validateEmail(email);
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        validateName(name);
        this.name = name.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Invalid Phone Number");
        }

        phoneNumber = phoneNumber.trim();
        validatePhoneNumber(phoneNumber);
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Name cannot be empty");
        }
    }

    private void validateEmail(String email) {
        if (email == null ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException("Invalid Email");
        }
    }

    private void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null ||
                !phoneNumber.matches("[6-9][0-9]{9}")) {

            throw new IllegalArgumentException("Invalid Phone Number");
        }
    }

    private void validateRegistrationDate(LocalDate date) {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid Registration Date");
        }
    }

    @Override
    public String toString() {
        return "[ MemberId: " + memberId
                + " Name: " + name
                + " Email: " + email
                + " Phone Number: " + phoneNumber
                + " ]";
    }
}
