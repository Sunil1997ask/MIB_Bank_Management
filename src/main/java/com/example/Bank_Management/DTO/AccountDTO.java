package com.example.Bank_Management.DTO;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountDTO {
    private String accountNumber;
    private String accountType;
    private BigDecimal balance;
    private boolean isActive;
    private ATMCardDTO atmCard;


}
