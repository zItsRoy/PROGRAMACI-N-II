package com.banco.back.model;

import java.time.LocalDateTime;

public class Transaction {
    private String fromAccount;
    private String toAccount;
    private double amount;
    private String description;
    private LocalDateTime timestamp;
    private TransactionStatus status;

    // ✅ Constructor actual (por defecto, timestamp = ahora)
    public Transaction(String fromAccount, String toAccount, double amount) {
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.status = TransactionStatus.PENDING;
        this.description = "Transferencia entre cuentas";
    }

    // ✅ Nuevo constructor (permite pasar fecha, descripción y estado)
    public Transaction(String fromAccount, String toAccount, double amount, String description, LocalDateTime timestamp, TransactionStatus status) {
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
        this.status = status;
    }

    // Getters
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public TransactionStatus getStatus() { return status; }

    // Setters
    public void setFromAccount(String fromAccount) { this.fromAccount = fromAccount; }
    public void setToAccount(String toAccount) { this.toAccount = toAccount; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setDescription(String description) { this.description = description; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setStatus(TransactionStatus status) { this.status = status; }
}
