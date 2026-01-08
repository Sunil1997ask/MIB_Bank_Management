package com.example.Bank_Management.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "atm_card")
public class ATMCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(unique = true, nullable = false, length = 16)
    private String cardNumber;

    @NotNull
    @Column(nullable = false)
    private String hashedPin;

    @NotNull
    @Column(nullable = false)
    private LocalDate expiryDate;

    @NotNull
    @Column(nullable = false)
    private Boolean isActive = true;

    @NotNull
    @Column(nullable = false)
    private Boolean isPinChanged = false;

    @Column(nullable = false)
    private int incorrectAttempts;

    @OneToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @OneToOne
    @JoinColumn(name = "account_no", nullable = true)
    @JsonBackReference
    private AccountDetails account;

    public ATMCard(String cardNumber, String hashedPin, LocalDate expiryDate, Boolean isActive, Boolean isPinChanged, Customer customer, AccountDetails account) {
        this.cardNumber = cardNumber;
        this.hashedPin = hashedPin;
        this.expiryDate = expiryDate;
        this.isActive = isActive;
        this.isPinChanged = isPinChanged;
        this.customer = customer;
        this.account = account;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public int getIncorrectAttempts() {
        return incorrectAttempts;
    }

    public void setIncorrectAttempts(int incorrectAttempts) {
        this.incorrectAttempts = incorrectAttempts;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getHashedPin() {
        return hashedPin;
    }

    public void setHashedPin(String hashedPin) {
        this.hashedPin = hashedPin;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public Boolean getPinChanged() {
        return isPinChanged;
    }

    public void setPinChanged(Boolean pinChanged) {
        isPinChanged = pinChanged;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public AccountDetails getAccount() {
        return account;
    }

    public void setAccount(AccountDetails account) {
        this.account = account;
    }

    public void incrementIncorrectAttempts() {
        this.incorrectAttempts++;
        if (this.incorrectAttempts >= 3) {
            this.isActive = false; // 🚨 Auto-deactivate card
        }
    }

    public void resetIncorrectAttempts() {
        this.incorrectAttempts = 0;
    }
}
