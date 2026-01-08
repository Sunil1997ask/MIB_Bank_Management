package com.example.Bank_Management.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ATMTransactionDTO {
    private String transactionId;
    private String fromAccountNo;
    private String toAccountNo;
    private BigDecimal amount;
    private String transactionMode;
    private BigDecimal updatedBalance;
}
