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
public class WithdrawDTO {
    private String accountNo;
    private BigDecimal amount;
    private String transactionMode;
    private String otp;
}
