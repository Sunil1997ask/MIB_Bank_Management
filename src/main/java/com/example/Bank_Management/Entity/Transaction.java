package com.example.Bank_Management.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID transactionId;

    @JsonBackReference
    @ManyToOne(optional = true)
    @JoinColumn(name = "from_account_id")
    private AccountDetails fromAccount;

    @JsonBackReference
    @ManyToOne(optional = true)
    @JoinColumn(name = "to_account_id")
    private AccountDetails toAccount;

    @NotNull
    @Column(nullable = false)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionMode transactionMode;

    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "Asia/Kolkata")
    @Column(nullable = false, updatable = false)
    private LocalDateTime transactionDate;

    @NotNull
    @Column(nullable = false)
    private BigDecimal balanceAfterTransaction;

    public Transaction() {}

    public Transaction(AccountDetails fromAccount, AccountDetails toAccount, BigDecimal amount,
                       TransactionType transactionType, TransactionMode transactionMode, BigDecimal balanceAfterTransaction) {
        setAmount(amount);
        setBalanceAfterTransaction(balanceAfterTransaction);
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.transactionType = transactionType;
        this.transactionMode = transactionMode;
    }

    //Getters & Setters with Validation
    public UUID getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(UUID transactionId) {
        this.transactionId = transactionId;
    }

    public AccountDetails getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(AccountDetails fromAccount) {
        this.fromAccount = fromAccount;
    }

    public AccountDetails getToAccount() {
        return toAccount;
    }

    public void setToAccount(AccountDetails toAccount) {
        this.toAccount = toAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero.");
        }
        this.amount = amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public TransactionMode getTransactionMode() {
        return transactionMode;
    }

    public void setTransactionMode(TransactionMode transactionMode) {
        this.transactionMode = transactionMode;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public BigDecimal getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }

    public void setBalanceAfterTransaction(BigDecimal balanceAfterTransaction) {
        if (balanceAfterTransaction == null || balanceAfterTransaction.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.balanceAfterTransaction = balanceAfterTransaction;
    }
}