package com.example.Bank_Management.Controller;

import com.example.Bank_Management.DTO.*;
import com.example.Bank_Management.Entity.Transaction;
import com.example.Bank_Management.Entity.TransactionMode;
import com.example.Bank_Management.Exception.InsufficientFundsException;
import com.example.Bank_Management.Service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;


@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

//  Deposit money into an account (No OTP required).
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponseDTO> deposit(
            @RequestParam String toAccountNo,
            @RequestParam BigDecimal amount,
            @RequestParam String transactionMode) {
        TransactionMode mode = TransactionMode.valueOf(transactionMode.toUpperCase());
        Transaction transaction = transactionService.deposit(toAccountNo, amount, mode);
        TransactionResponseDTO responseDTO = new TransactionResponseDTO(transaction);
        return ResponseEntity.ok(responseDTO);
    }

//  Withdraw money from an account (Requires OTP).
    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(@RequestBody WithdrawDTO withdrawDTO)
            throws InsufficientFundsException {
        TransactionMode mode = TransactionMode.valueOf(withdrawDTO.getTransactionMode().toUpperCase());
        Transaction transaction = transactionService.withdraw(withdrawDTO.getAccountNo(), withdrawDTO.getAmount(),mode, withdrawDTO.getOtp());
        return ResponseEntity.ok(transaction);
    }

//  Transfer money between accounts (Requires OTP).
    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@RequestBody TransferDTO transferDTO)
            throws InsufficientFundsException {
        TransactionMode mode = TransactionMode.valueOf(transferDTO.getTransactionMode().toUpperCase());
        Transaction transaction = transactionService.transfer(transferDTO.getFromAccountNo(), transferDTO.getToAccountNo(), transferDTO.getAmount(), mode, transferDTO.getOtp());
        return ResponseEntity.ok(transaction);
    }

//  Withdraw money using an ATM Card (Requires PIN & OTP).
//    @PostMapping("/withdraw-atm")
//    public ResponseEntity<Transaction> withdrawUsingATM(@RequestBody AtmWithdrawDTO atmWithdrawDTO) throws InsufficientFundsException {
//        Transaction transaction = transactionService.withdrawUsingATM(atmWithdrawDTO.getCardNumber(), atmWithdrawDTO.getPin(), atmWithdrawDTO.getAmount(), atmWithdrawDTO.getOtp());
//        return ResponseEntity.ok(transaction);
//    }

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER')")
    @PostMapping("/withdraw-atm")
    public ResponseEntity<ATMTransactionDTO> withdrawUsingATM(@RequestBody AtmWithdrawDTO atmWithdrawDTO)
            throws InsufficientFundsException {
        ATMTransactionDTO dto = transactionService.withdrawUsingATM(
                atmWithdrawDTO.getCardNumber(),
                atmWithdrawDTO.getPin(),
                atmWithdrawDTO.getAmount(),
                atmWithdrawDTO.getOtp()
        );
        return ResponseEntity.ok(dto);
    }

//  Send OTP for transactions (Withdrawal/Transfer).
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendTransactionOtp(@RequestParam String accountNo) {
        transactionService.sendTransactionOtp(accountNo);
        return ResponseEntity.ok("OTP sent successfully to registered email.");
    }

    @PostMapping("/send-otp/atm")
    public ResponseEntity<String> sendOtpForAtmCard(@RequestParam String cardNumber) {
        transactionService.sendOtpForAtmCard(cardNumber);
        return ResponseEntity.ok("OTP sent successfully to registered email.");
    }

    @GetMapping("/customer/{customerId}")
    public List<Transaction> getCustomerTransactionHistory(
            @PathVariable String customerId) {

        return transactionService.getRecentTransactionsByCustomerId(customerId);
    }
}
