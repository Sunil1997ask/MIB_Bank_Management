package com.example.Bank_Management.Service;

import com.example.Bank_Management.DTO.ATMTransactionDTO;
import com.example.Bank_Management.Entity.*;
import com.example.Bank_Management.Exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionService {
    void sendTransactionOtp(String accountNo);
    void validateAccountStatus(AccountDetails account);
    Transaction deposit(String toAccountNo, BigDecimal amount, TransactionMode transactionMode);
    Transaction withdraw(String fromAccountNo, BigDecimal amount, TransactionMode transactionMode, String otp)
            throws InsufficientFundsException;
    Transaction transfer(String fromAccountNo, String toAccountNo, BigDecimal amount, TransactionMode transactionMode, String otp)
            throws InsufficientFundsException;
    void validateOtpBeforeTransaction(AccountDetails account, String otp);
//    Transaction withdrawUsingATM(String cardNumber, String pin, BigDecimal amount, String otp)
//            throws InsufficientFundsException;
    ATMTransactionDTO withdrawUsingATM(String cardNumber,
                                   String pin,
                                   BigDecimal amount,
                                   String otp) throws InsufficientFundsException;
    void sendChangePinEmail(ATMCard atmCard);
    void sendCardBlockedEmail(ATMCard atmCard);
    void sendOtpForAtmCard(String cardNumber);
    List<Transaction> getRecentTransactionsByCustomerId(String customerId);

}