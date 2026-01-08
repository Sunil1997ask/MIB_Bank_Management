package com.example.Bank_Management.Service;

import com.example.Bank_Management.DTO.AccountRequestDTO;
import com.example.Bank_Management.DTO.AccountResponseDTO;
import com.example.Bank_Management.DTO.CustomerFullDetailsDTO;
import com.example.Bank_Management.Entity.AccountDetails;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface AccountDetailsService {
//    AccountDetails createAccount(AccountDetails accountDetails, String customerID);
    AccountResponseDTO createAccount(AccountRequestDTO accountRequestDTO, String customerId);
    AccountResponseDTO getByAccountNo(String accountNo);
    List<AccountDetails> getAllAccounts();
    void deactivateAccountByCustomerId(String customerId);
    void activateAccountByCustomerId(String customerId);
//    CustomerFullDetailsDTO getFullCustomerDetailsById(String customerId);
CustomerFullDetailsDTO getFullCustomerDetailsByIdSecure(String requestedCustomerId, Authentication auth);
}