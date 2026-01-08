package com.example.Bank_Management.DTO;

import com.example.Bank_Management.Entity.AccountDetails;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountResponseDTO {
    private String accountNo;
    private String accountType;

    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal balance;
    private String ifscCode;
    private String bankName;
    private Boolean isActive;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private String customerId;
    private String customerName;

    public AccountResponseDTO() {}

    public AccountResponseDTO(String accountNo, String accountType, BigDecimal balance,
                              String ifscCode, String bankName, Boolean isActive,
                              LocalDateTime createdAt, String customerId, String customerName) {
        this.accountNo = accountNo;
        this.accountType = accountType;
        this.balance = balance;
        this.ifscCode = ifscCode;
        this.bankName = bankName;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.customerId = customerId;
        this.customerName = customerName;
    }

    public AccountResponseDTO(AccountDetails account) {
    }


    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }


}