package com.example.Bank_Management.DTO;

import java.math.BigDecimal;

public class AccountRequestDTO {
    private String accountType;
    private BigDecimal balance;
    private String email;

    public AccountRequestDTO() {}

    public AccountRequestDTO(String accountType, BigDecimal balance,String email) {
        this.accountType = accountType;
        this.balance = balance;
        this.email = email;
    }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
}
