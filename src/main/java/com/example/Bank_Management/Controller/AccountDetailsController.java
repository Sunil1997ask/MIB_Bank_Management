package com.example.Bank_Management.Controller;

import com.example.Bank_Management.DTO.AccountRequestDTO;
import com.example.Bank_Management.DTO.CustomerFullDetailsDTO;
import com.example.Bank_Management.Service.AccountDetailsService;
import com.example.Bank_Management.DTO.AccountResponseDTO;
import com.example.Bank_Management.Entity.AccountDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/accounts")
public class AccountDetailsController {

    private static final Logger logger = LoggerFactory.getLogger(AccountDetailsController.class);

    @Autowired
    private AccountDetailsService accountDetailsService;

    @PreAuthorize("hasAnyAuthority('ROLE_BANK_STAFF', 'ROLE_BANK_MANAGER')")
    @PostMapping("/createAccountWithCustomerId/{customerId}")
    public ResponseEntity<Map<String, Object>> createAccount(
            @RequestBody AccountRequestDTO accountRequestDTO,
            @PathVariable String customerId) {
        logger.info("Received request to create account for customer ID: {}", customerId);
        AccountResponseDTO responseDTO = accountDetailsService.createAccount(accountRequestDTO, customerId);
        return ResponseEntity.ok(Map.of("message", "Account created successfully", "accountDetails", responseDTO));
    }

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_BANK_STAFF', 'ROLE_BANK_MANAGER')")
    @GetMapping("/getAccountByAccountNo/{accountNo}")
    public ResponseEntity<Map<String, Object>> getByAccountNo(@PathVariable String accountNo) {
        logger.info("Received request to get account by accountNo: {}", accountNo);
        AccountResponseDTO accountDetails = accountDetailsService.getByAccountNo(accountNo);
        return ResponseEntity.ok(Map.of("message", "Account retrieved successfully", "accountDetails", accountDetails));
    }

    @PreAuthorize("hasAuthority('ROLE_BANK_STAFF','ROLE_BANK_MANAGER')")
    @GetMapping("/getAllAccount")
    public ResponseEntity<Map<String, Object>> getAllAccounts() {
        List<AccountDetails> allAccounts = accountDetailsService.getAllAccounts();
        return ResponseEntity.ok(Map.of("message", "All accounts retrieved successfully", "accounts", allAccounts));
    }

    @PreAuthorize("hasAnyAuthority('ROLE_BANK_STAFF')")
    @PutMapping("/deactivateAccByCustId/{cust_Id}")
    public ResponseEntity<Map<String, String>> deactivateAccountByCustomerId(@PathVariable String cust_Id) {
        accountDetailsService.deactivateAccountByCustomerId(cust_Id);
        return ResponseEntity.ok(Map.of("message", "Account and ATM card deactivated successfully"));
    }

    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @PutMapping("/activateAccByCustId/{cust_Id}")
    public ResponseEntity<Map<String, String>> activateAccountByCustomerId(@PathVariable String cust_Id) {
        accountDetailsService.activateAccountByCustomerId(cust_Id);
        return ResponseEntity.ok(Map.of("message", "Account and ATM card activated successfully"));
    }

//    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
//    @GetMapping("/getFullCustomerDetails/{customerId}")
//    public ResponseEntity<CustomerFullDetailsDTO> getFullCustomerDetails(@PathVariable String customerId) {
//        CustomerFullDetailsDTO customerDetails = accountDetailsService.getFullCustomerDetailsById(customerId);
//        return ResponseEntity.ok(customerDetails);
//    }

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_BANK_STAFF', 'ROLE_BANK_MANAGER')")
    @GetMapping("/getFullCustomerDetails/{customerId}")
    public ResponseEntity<CustomerFullDetailsDTO> getFullCustomerDetails(
            @PathVariable String customerId,
            Authentication authentication
    ) {
        CustomerFullDetailsDTO customerDetails = accountDetailsService
                .getFullCustomerDetailsByIdSecure(customerId, authentication);
        return ResponseEntity.ok(customerDetails);
    }

}