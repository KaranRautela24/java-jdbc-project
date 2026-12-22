

package com.cyberwatch;

public class User {

    private int userId;
    private String fullName;
    private String username;
    private String email;
    private String passwordHash;
    private String role;
    private String accountStatus;

    // Constructor for registration
    public User(String fullName, String username,
                String email, String passwordHash) {

        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = "USER";
        this.accountStatus = "ACTIVE";
    }

    // Constructor for retrieving users from database
    public User(int userId, String fullName, String username,
                String email, String passwordHash,
                String role, String accountStatus) {

        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.accountStatus = accountStatus;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
}