package com.banco.back.model;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber;
    private AccountType type;
    private double balance;
    private List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, AccountType type, double balance) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.balance = balance;
    }

    // Getters y Setters
    public String getAccountNumber() { return accountNumber; }
    public AccountType getType() { return type; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }

    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public void setType(AccountType type) { this.type = type; }
    public void setBalance(double balance) { this.balance = balance; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }
}