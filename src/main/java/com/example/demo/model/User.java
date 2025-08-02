package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    private Long userId;

    private String first_name;
    private double account_balance;
    
    public enum Role {
        ADMIN, CUSTOMER
    }
    
    private String username;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;
    
    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
    
    public String getUsername() { // ✅ Needed for Spring Security
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() { // ✅ Needed for Spring Security
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public String getFirstName() {
        return first_name;
    }

    public void setFirstName(String firstName) {
        this.first_name = firstName;
    }


    public double getAccountBalance() {
        return account_balance;
    }

    public void setAccountBalance(double accountBalance) {
        this.account_balance = accountBalance;
    }

    public Long getUserId() {
        return userId;
    }
}
