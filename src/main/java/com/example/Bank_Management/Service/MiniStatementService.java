package com.example.Bank_Management.Service;


import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Entity.Transaction;
import jakarta.mail.MessagingException;
import java.io.IOException;
import java.util.List;

public interface MiniStatementService {
    String requestMiniStatement(String customerId) throws MessagingException;
    String approveAndSendMiniStatement(Long requestId) throws IOException, MessagingException;
    byte[] generateMiniStatementPdf(Customer customer) throws IOException;
    List<Transaction> getLatestTransactions(Customer customer);


}

