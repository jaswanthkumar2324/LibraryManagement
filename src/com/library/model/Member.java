
package com.library.model;

import java.time.LocalDate;
import java.util.Locale;

public class Member {

    private final String memberId;
    private String name;
    private String email;
    private String phoneNumber;
    private final LocalDate registrationDate;
    private boolean active;

    public Member(String memberId, String name, String email,
                  String phoneNumber, LocalDate registrationDate,
                  boolean active) {

        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be empty.");
        }

        validateName(name);
        validateEmail(email);
        validatePhoneNumber(phoneNumber);
        validateRegistrationDate(registrationDate);

        this.memberId = memberId.trim();
        this.name = name.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.phoneNumber = phoneNumber.trim();
        this.registrationDate = registrationDate;
        this.active = active;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public void changeName(String name) {
        validateName(name);
        this.name = name.trim();
    }

    public void changeEmail(String email) {
        validateEmail(email);
        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    public void changePhoneNumber(String phoneNumber) {
        validatePhoneNumber(phoneNumber);
        this.phoneNumber = phoneNumber.trim();
    }

    public void updateDetails(String name, String email, String phoneNumber) {
        validateName(name);
        validateEmail(email);
        validatePhoneNumber(phoneNumber);
        this.name = name.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.phoneNumber = phoneNumber.trim();
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private void validateName(String name) {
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

    private void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null ||
                !phoneNumber.trim().matches("[6-9][0-9]{9}")) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
    }

    private void validateRegistrationDate(LocalDate date) {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid registration date.");
        }
    }

    @Override
    public String toString() {
        return "[ Member ID: " + memberId
                + ", Name: " + name
                + ", Status: " + (active ? "Active" : "Inactive")
                + " ]";
    }
}
