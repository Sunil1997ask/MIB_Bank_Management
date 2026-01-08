package com.example.Bank_Management.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AtmWithdrawDTO {
    private String cardNumber;
    private String pin;
    private BigDecimal amount;
    private String otp;
}
