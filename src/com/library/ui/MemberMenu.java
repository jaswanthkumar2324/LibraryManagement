package com.library.ui;

import com.library.service.MemberOperations;
import com.library.model.Member;
import com.library.exception.MemberNotFoundException;

import java.util.List;
import java.util.Scanner;

public class MemberMenu {

    private final Scanner scanner;
    private final MemberOperations memberService;

    public MemberMenu(Scanner scanner, MemberOperations memberService) {
        this.scanner = scanner;
        this.memberService = memberService;
    }

    private boolean hasMembers() {
        if (memberService.getAllMembers().isEmpty()) {
            System.out.println("No members registered yet.");
            return false;
        }

        return true;
    }

    public void showMenu() {
        boolean running = true;

        while (running) {
            ConsoleUI.clearScreen();
            System.out.println("\n===== MEMBER MANAGEMENT =====");
            System.out.println("1. Register Member");
            System.out.println("2. View All Members");
            System.out.println("3. Search Member");
            System.out.println("4. View Member by ID");
            System.out.println("5. Update Member");
            System.out.println("6. Activate Member");
            System.out.println("7. Deactivate Member");
            System.out.println("8. Delete Member");
            System.out.println("0. Go Back");
            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                ConsoleUI.pauseForEnter(scanner);
                continue;
            }

            ConsoleUI.clearScreen();
            switch (choice) {
                case 1:
                    registerMember();
                    break;
                case 2:
                    viewAllMembers();
                    break;
                case 3:
                    searchMember();
                    break;
                case 4:
                    viewMemberById();
                    break;
                case 5:
                    updateMember();
                    break;
                case 6:
                    activateMember();
                    break;
                case 7:
                    deactivateMember();
                    break;
                case 8:
                    deleteMember();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }

            if (choice != 0) {
                ConsoleUI.pauseForEnter(scanner);
            }
        }
    }

    private void registerMember() {
        System.out.println("\n===== REGISTER MEMBER =====");

        try {
            String name;
            while (true) {
                System.out.print("Enter Member Name: ");
                name = scanner.nextLine().trim();
                try {
                    memberService.validateName(name);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage() + " Try again.");
                }
            }

            String email;

            while (true) {
                System.out.print("Enter Email: ");
                email = scanner.nextLine().trim();

                if (email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                    if (memberService.isEmailRegistered(email)) {
                        System.out.println("Email already registered. Try another email.");
                        continue;
                    }

                    break;
                }

                System.out.println("Invalid email! Please enter a valid email.");
            }

            String phone;

            while (true) {
                System.out.print("Enter Phone Number: ");
                phone = scanner.nextLine().trim();

                if (phone.matches("[6-9][0-9]{9}")) {
                    if (memberService.isPhoneRegistered(phone)) {
                        System.out.println("Phone number already registered. Try another number.");
                        continue;
                    }

                    break;
                }

                System.out.println("Invalid phone number! Please enter a valid 10-digit number.");
            }

            Member member = memberService.registerMember(name, email, phone);

            System.out.println("Member registered successfully!");
            System.out.println("Generated Member ID: " + member.getMemberId());

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllMembers() {
        System.out.println("\n===== ALL REGISTERED MEMBERS =====");

        List<Member> members = memberService.getAllMembers();

        if (members.isEmpty()) {
            System.out.println("No members registered yet.");
            return;
        }

        for (Member member : members) {
            System.out.println("----------------------------");
            System.out.println(member);
        }

        System.out.println("----------------------------");
    }

    private void searchMember() {
        System.out.println("\n===== SEARCH MEMBER =====");

        try {
            String name;
            while (true) {
                System.out.print("Enter Member Name: ");
                name = scanner.nextLine().trim();
                try {
                    memberService.validateName(name);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage() + " Try again.");
                }
            }

            List<Member> members = memberService.searchByName(name);

            if (members.isEmpty()) {
                System.out.println("No members found with name: " + name);
                return;
            }

            for (Member member : members) {
                System.out.println("----------------------------");
                System.out.println(member);
            }

            System.out.println("----------------------------");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewMemberById() {
        System.out.println("\n===== VIEW MEMBER BY ID =====");

        if (!hasMembers()) {
            return;
        }

        while (true) {
            try {
                System.out.print("Enter Member ID: ");
                String memberId = scanner.nextLine().trim();

                Member member = memberService.getMemberById(memberId);

                System.out.println("----------------------------");
                System.out.println(member);
                System.out.println("----------------------------");
                return;
            } catch (MemberNotFoundException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            }
        }
    }


    private void updateMember() {
        System.out.println("\n===== UPDATE MEMBER =====");

        if (!hasMembers()) {
            return;
        }

        String memberId;
        Member member;
        while (true) {
            try {
                System.out.print("Enter Member ID: ");
                memberId = scanner.nextLine().trim();
                member = memberService.getMemberById(memberId);

                if (!member.isActive()) {
                    System.out.println("Inactive members cannot be updated. Enter an active Member ID.");
                    continue;
                }
                break;
            } catch (MemberNotFoundException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage() + " Please try again.");
            }
        }

        try {
            boolean running = true;

            while (running) {
                System.out.println("\n===== UPDATE MEMBER DETAILS =====");
                System.out.println("Current Name: " + member.getName());
                System.out.println("Current Email: " + member.getEmail());
                System.out.println("Current Phone: " + member.getPhoneNumber());

                System.out.println("\n1. Update Name");
                System.out.println("2. Update Email");
                System.out.println("3. Update Phone Number");
                System.out.println("0. Go Back");
                System.out.print("Enter your choice: ");

                int choice;

                try {
                    choice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        while (true) {
                            System.out.print("Enter New Name: ");
                            String name = scanner.nextLine();

                            try {
                                memberService.updateMemberName(memberId, name);
                                System.out.println("Name updated successfully!");
                                break;
                            } catch (IllegalArgumentException e) {
                                System.out.println(e.getMessage());
                            }
                        }
                        break;

                    case 2:
                        updateMemberEmail(memberId);
                        break;

                    case 3:
                        updateMemberPhone(memberId);
                        break;

                    case 0:
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

                member = memberService.getMemberById(memberId);
            }

        } catch (MemberNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateMemberEmail(String memberId) {
        while (true) {
            System.out.print("Enter New Email: ");
            String email = scanner.nextLine();

            try {
                memberService.updateMemberEmail(memberId, email);
                System.out.println("Email updated successfully!");
                break;

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void updateMemberPhone(String memberId) {
        while (true) {
            System.out.print("Enter New Phone Number: ");
            String phone = scanner.nextLine();

            try {
                memberService.updateMemberPhone(memberId, phone);
                System.out.println("Phone number updated successfully!");
                break;

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }


    private void activateMember() {
        if (!hasMembers()) {
            return;
        }
        System.out.println("\n===== ACTIVATE MEMBER =====");

        while (true) {
            try {
                System.out.print("Enter Member ID: ");
                String memberId = scanner.nextLine().trim();

                memberService.activateMember(memberId);

                System.out.println("Member activated successfully!");
                break;

            } catch (MemberNotFoundException e) {
                System.out.println("Invalid Member ID! Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid Member ID! " + e.getMessage() + " Please try again.");
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
                break;
            }
        }
    }

    private void deactivateMember() {
        if (!hasMembers()) {
            return;
        }
        System.out.println("\n===== DEACTIVATE MEMBER =====");

        while (true) {
            try {
                System.out.print("Enter Member ID: ");
                String memberId = scanner.nextLine().trim();

                memberService.deactivateMember(memberId);

                System.out.println("Member deactivated successfully!");
                break;

            } catch (MemberNotFoundException e) {
                System.out.println("Invalid Member ID! Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid Member ID! " + e.getMessage() + " Please try again.");
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
                break;
            }
        }
    }

    private void deleteMember() {
        if (!hasMembers()) {
            return;
        }
        System.out.println("\n===== DELETE MEMBER =====");

        while (true) {
            try {
                System.out.print("Enter Member ID: ");
                String memberId = scanner.nextLine().trim();

                memberService.deleteMember(memberId);

                System.out.println("Member deleted successfully!");
                break;

            } catch (MemberNotFoundException e) {
                System.out.println("Invalid Member ID! Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid Member ID! " + e.getMessage() + " Please try again.");
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
                break;
            }
        }
    }
}
