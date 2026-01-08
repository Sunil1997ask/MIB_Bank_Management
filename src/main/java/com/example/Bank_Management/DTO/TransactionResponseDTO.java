package com.example.Bank_Management.DTO;

import com.example.Bank_Management.Entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponseDTO {
    private UUID transactionId;
    private BigDecimal amount;
    private String transactionMode;
    private BigDecimal updatedBalance;
    private String accountNumber;

    public TransactionResponseDTO(Transaction transaction){
        this.transactionId = transaction.getTransactionId();
        this.amount=transaction.getAmount();
        this.transactionMode = transaction.getTransactionMode().toString();
        this.updatedBalance = transaction.getBalanceAfterTransaction();
        this.accountNumber = transaction.getToAccount().getAccountNo();

    }
}
