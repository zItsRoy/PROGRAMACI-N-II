package com.banco.back.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String username;
    private String password;
    private String email;
    private List<Account> accounts = new ArrayList<>();
    private boolean active = true;

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        // Crear cuentas por defecto
        this.accounts.add(new Account("ACC-001", AccountType.CHECKING, 1000.0));
        this.accounts.add(new Account("ACC-002", AccountType.SAVINGS, 5000.0));
    }

    // Getters y Setters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public List<Account> getAccounts() { return accounts; }
    public boolean isActive() { return active; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email) { this.email = email; }
    public void setAccounts(List<Account> accounts) { this.accounts = accounts; }
    public void setActive(boolean active) { this.active = active; }
}