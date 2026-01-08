package com.example.Bank_Management.DTO;

import jakarta.annotation.security.DenyAll;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransferDTO {
    private String fromAccountNo;
    private String toAccountNo;
    private BigDecimal amount;
    private String transactionMode;
    private String otp;
}
