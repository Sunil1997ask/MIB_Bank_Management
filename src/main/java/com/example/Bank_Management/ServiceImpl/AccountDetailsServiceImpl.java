package com.example.Bank_Management.ServiceImpl;

import com.example.Bank_Management.DTO.*;
import com.example.Bank_Management.Entity.ATMCard;
import com.example.Bank_Management.Entity.AccountDetails;
import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Exception.AccountNotFoundException;
import com.example.Bank_Management.Exception.CustomerNotFoundException;
import com.example.Bank_Management.Exception.UnauthorizedAccessException;
import com.example.Bank_Management.Repository.ATMCardRepository;
import com.example.Bank_Management.Repository.AccountDetailsRepository;
import com.example.Bank_Management.Repository.CustomerRepository;
import com.example.Bank_Management.Repository.TransactionRepository;
import com.example.Bank_Management.Service.ATMCardService;
import com.example.Bank_Management.Service.AccountDetailsService;
import com.example.Bank_Management.Service.EmailServices;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountDetailsServiceImpl implements AccountDetailsService {

    @Value("${customer.account.status.needToCreate}")
    private String needToCreateAccountStatus;

    @Value("${customer.account.status.created}")
    private String createdAccountStatus;

    @Value("${bank.ifscCode}")
    private String defaultIfscCode;

    @Value("${bank.bankName}")
    private String defaultBankName;

    private static final Logger logger = LoggerFactory.getLogger(AccountDetailsServiceImpl.class);
    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("5000");

    private final AccountDetailsRepository accountDetailsRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final EmailServices emailServices;
    private final ATMCardService atmCardService;
    private final ATMCardRepository atmCardRepository;

    @Autowired
    public AccountDetailsServiceImpl(
            AccountDetailsRepository accountDetailsRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository,
            EmailServices emailServices,
            ATMCardService atmCardService,
            ATMCardRepository atmCardRepository) {
        this.accountDetailsRepository = accountDetailsRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.emailServices = emailServices;
        this.atmCardService = atmCardService;
        this.atmCardRepository = atmCardRepository;
    }

    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO accountRequestDTO, String customerId) {
        logger.info("Initiating account creation for Customer ID: {}", customerId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found for ID: {}", customerId);
                    return new CustomerNotFoundException("Customer not found with ID: " + customerId);
                });
        AccountDetails accountDetails = buildAccountDetails(accountRequestDTO, customer);
        accountDetailsRepository.save(accountDetails);
        logger.info("Account created successfully! Account No: {}", accountDetails.getAccountNo());
        customer.setAccountStatus(createdAccountStatus);
        customerRepository.save(customer);
        logger.info("Customer account status updated to CREATED for ID: {}", customerId);
        ATMCard atmCard = atmCardService.createATMCard(accountDetails, customer);
        logger.info("ATM Card Created: {} for Account No: {}", atmCard.getCardNumber(), accountDetails.getAccountNo());
        emailServices.sendAccountCreationEmail(customer, accountDetails, atmCard);
        return mapToResponseDTO(accountDetails);
    }

    private AccountDetails buildAccountDetails(AccountRequestDTO accountRequestDTO, Customer customer) {
        return AccountDetails.builder()
                .accountType(accountRequestDTO.getAccountType())
                .balance((accountRequestDTO.getBalance() == null || accountRequestDTO.getBalance().compareTo(MINIMUM_BALANCE) < 0)
                        ? MINIMUM_BALANCE
                        : accountRequestDTO.getBalance())
                .email(accountRequestDTO.getEmail())
                .accountNo(generateUniqueAccountNo())
                .customer(customer)
                .ifscCode(defaultIfscCode)
                .bankName(defaultBankName)
                .isActive(true)
                .build();
    }

    private AccountResponseDTO mapToResponseDTO(AccountDetails accountDetails) {
        return new AccountResponseDTO(
                accountDetails.getAccountNo(),
                accountDetails.getAccountType(),
                accountDetails.getBalance(),
                accountDetails.getIfscCode(),
                accountDetails.getBankName(),
                accountDetails.getIsActive(),
                accountDetails.getCreatedAt(),
                accountDetails.getCustomer().getCustomerId(),
                accountDetails.getCustomer().getFullName()
        );
    }

    public AccountResponseDTO getByAccountNo(String accountNo) {
        logger.info("Fetching details for Account No: {}", accountNo);
        AccountDetails account = accountDetailsRepository.findById(accountNo)
                .orElseThrow(() -> {
                    logger.error("Account not found: {}", accountNo);
                    return new AccountNotFoundException("Account not found with account number: " + accountNo);
                });
        Customer customer = Optional.ofNullable(account.getCustomer())
                .orElseThrow(() -> {
                    logger.error("Customer details missing for Account No: {}", accountNo);
                    return new CustomerNotFoundException("Customer details not found for account: " + accountNo);
                });
        logger.info("Account details retrieved successfully for Account No: {}", accountNo);
        return new AccountResponseDTO(
                account.getAccountNo(),
                account.getAccountType(),
                account.getBalance(),
                account.getIfscCode(),
                account.getBankName(),
                account.getIsActive(),
                account.getCreatedAt(),
                customer.getCustomerId(),
                customer.getFullName()
        );
    }

    public List<AccountDetails> getAllAccounts() {
        return accountDetailsRepository.findAll();
    }

    @Transactional
    public void deactivateAccountByCustomerId(String customerId) {
        List<AccountDetails> accounts = accountDetailsRepository.findByCustomerCustomerId(customerId);
        if (accounts.isEmpty()) {
            throw new AccountNotFoundException("No accounts found for customer ID: " + customerId);
        }
        for (AccountDetails account : accounts) {
            if (account.getAtmCard() != null) {
                ATMCard atmCard = account.getAtmCard();
                atmCard.setIsActive(false);
                atmCardRepository.save(atmCard);
            }
            account.setIsActive(false);
            accountDetailsRepository.save(account);
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
        customer.setAccountStatus(needToCreateAccountStatus); // Change status
        customerRepository.save(customer);
        emailServices.sendAccountDeactivationEmail(customer);
        logger.info("Deactivated all accounts and associated ATM cards for Customer ID: {}", customerId);
    }

    @Transactional
    public void activateAccountByCustomerId(String customerId) {
        List<AccountDetails> accounts = accountDetailsRepository.findByCustomerCustomerId(customerId);
        if (accounts.isEmpty()) {
            throw new AccountNotFoundException("No accounts found for customer ID: " + customerId);
        }
        for (AccountDetails account : accounts) {
            if (account.getAtmCard() != null) {
                ATMCard atmCard = account.getAtmCard();
                atmCard.setIsActive(true);
                atmCardRepository.save(atmCard);
            }
            account.setIsActive(true);
            accountDetailsRepository.save(account);
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
        customer.setAccountStatus(createdAccountStatus); // Change status
        customerRepository.save(customer);
        emailServices.sendAccountActivationEmail(customer);
        logger.info("Activated all accounts and ATM cards for Customer ID: {}", customerId);
    }

    private String generateUniqueAccountNo() {
        SecureRandom random = new SecureRandom();
        String accountNo;
        do {
            accountNo = "43790015" + (1000000 + random.nextInt(9000000));
        } while (accountDetailsRepository.existsById(accountNo));
        logger.info("Generated unique Account No: {}", accountNo);
        return accountNo;
    }

//    @Transactional
//    public CustomerFullDetailsDTO getFullCustomerDetailsById(String customerId) {
//        Customer customer = customerRepository.findById(customerId)
//                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
//
//        List<AccountDetails> accountList = accountDetailsRepository.findByCustomerCustomerId(customerId);
//
//        List<AccountDTO> accountDTOs = accountList.stream().map(account -> {
//            AccountDTO accDTO = new AccountDTO();
//            accDTO.setAccountNumber(account.getAccountNo());  // ✅ Ensure this is set!
//            accDTO.setAccountType(account.getAccountType());
//            accDTO.setBalance(account.getBalance());
//            accDTO.setActive(account.getIsActive());
//
//            ATMCard atmCard = account.getAtmCard();
//            if (atmCard != null) {
//                ATMCardDTO atmDTO = new ATMCardDTO();
//                atmDTO.setIsActive(atmCard.getIsActive());
//                accDTO.setAtmCard(atmDTO);
//            }
//
//            return accDTO;
//        }).collect(Collectors.toList());
//
//        CustomerFullDetailsDTO dto = new CustomerFullDetailsDTO();
//        dto.setCustomerId(customer.getCustomerId());
//        dto.setFullName(customer.getFullName());
//        dto.setEmail(customer.getEmail());
//        dto.setAccountStatus(customer.getAccountStatus());
//        dto.setAccounts(accountDTOs);
//
//        return dto;
//    }

    @Transactional
    public CustomerFullDetailsDTO getFullCustomerDetailsByIdSecure(String requestedCustomerId, Authentication authentication) {
        String loggedInUsername = authentication.getName();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        boolean isManagerOrStaff = authorities.stream().anyMatch(auth ->
                auth.getAuthority().equals("ROLE_BANK_MANAGER") ||
                        auth.getAuthority().equals("ROLE_BANK_STAFF")
        );

        if (!isManagerOrStaff) {
            Customer loggedInCustomer = customerRepository.findByUserName(loggedInUsername)
                    .orElseThrow(() -> new AccessDeniedException("Unauthorized user."));

            if (!loggedInCustomer.getCustomerId().equals(requestedCustomerId)) {
                throw new AccessDeniedException("You are not allowed to access another customer's data.");
            }
        }

        return getFullCustomerDetailsById(requestedCustomerId);
    }

    @Transactional
    public CustomerFullDetailsDTO getFullCustomerDetailsById(String customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        List<AccountDetails> accountList = accountDetailsRepository.findByCustomerCustomerId(customerId);

        List<AccountDTO> accountDTOs = accountList.stream().map(account -> {
            AccountDTO accDTO = new AccountDTO();
            accDTO.setAccountNumber(account.getAccountNo());
            accDTO.setAccountType(account.getAccountType());
            accDTO.setBalance(account.getBalance());
            accDTO.setActive(account.getIsActive());

            ATMCard atmCard = account.getAtmCard();
            if (atmCard != null) {
                ATMCardDTO atmDTO = new ATMCardDTO();
                atmDTO.setIsActive(atmCard.getIsActive());
                accDTO.setAtmCard(atmDTO);
            }

            return accDTO;
        }).collect(Collectors.toList());

        CustomerFullDetailsDTO dto = new CustomerFullDetailsDTO();
        dto.setCustomerId(customer.getCustomerId());
        dto.setFullName(customer.getFullName());
        dto.setEmail(customer.getEmail());
        dto.setAccountStatus(customer.getAccountStatus());
        dto.setAccounts(accountDTOs);

        return dto;
    }



}
