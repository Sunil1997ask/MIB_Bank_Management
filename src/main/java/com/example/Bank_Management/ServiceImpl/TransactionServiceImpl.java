package com.example.Bank_Management.ServiceImpl;

import com.example.Bank_Management.DTO.ATMTransactionDTO;
import com.example.Bank_Management.DTO.TransactionResponseDTO;
import com.example.Bank_Management.Repository.CustomerRepository;
import com.example.Bank_Management.Service.ATMCardService;
import com.example.Bank_Management.Service.EmailServices;
import com.example.Bank_Management.Service.TransactionService;
import com.example.Bank_Management.Entity.*;
import com.example.Bank_Management.Exception.AccountNotFoundException;
import com.example.Bank_Management.Exception.InsufficientFundsException;
import com.example.Bank_Management.Repository.ATMCardRepository;
import com.example.Bank_Management.Repository.AccountDetailsRepository;
import com.example.Bank_Management.Repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {
    private static final BigDecimal MINIMUM_BALANCE = BigDecimal.valueOf(5000);
    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final AccountDetailsRepository accountDetailsRepository;
    private final ATMCardRepository atmCardRepository;
    private final EmailServices emailServices;
    private final PasswordEncoder passwordEncoder;
    private final ATMCardService atmCardService;
    private final CustomerRepository customerRepository;


    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  AccountDetailsRepository accountDetailsRepository,
                                  ATMCardRepository atmCardRepository,
                                  EmailServices emailServices,
                                  PasswordEncoder passwordEncoder,
                                  ATMCardService atmCardService,
                                  CustomerRepository customerRepository){
        this.transactionRepository = transactionRepository;
        this.accountDetailsRepository = accountDetailsRepository;
        this.atmCardRepository = atmCardRepository;
        this.emailServices = emailServices;
        this.passwordEncoder = passwordEncoder;
        this.atmCardService= atmCardService;
        this.customerRepository=customerRepository;
    }




    //  Generates and sends an OTP for a withdrawal or transfer request.
    public void sendTransactionOtp(String accountNo) {
        logger.info("Generating OTP for account: {}", accountNo);
        AccountDetails account = accountDetailsRepository.findById(accountNo)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNo));
        if (account.getCustomer() == null || account.getCustomer().getEmail() == null) {
            throw new RuntimeException("Customer email not available for OTP sending.");
        }
        String email = account.getCustomer().getEmail();
        emailServices.sendOtp(email);
        logger.info("OTP sent successfully to {}", email);
    }

    //  Validate if the account and ATM card are active before processing any transaction.
    public void validateAccountStatus(AccountDetails account) {
        if (account == null || !account.getIsActive()) {
            throw new IllegalStateException("Transaction failed: Account is deactivated.");
        }
        if (account.getAtmCard() != null && !account.getAtmCard().getIsActive()) {
            throw new IllegalStateException("Transaction failed: ATM card is deactivated.");
        }
    }
    //  Deposit money into an account.
    @Transactional
    public Transaction deposit(String toAccountNo, BigDecimal amount, TransactionMode transactionMode) {
        logger.info("Initiating deposit: toAccountNo={}, amount={}, transactionMode={}", toAccountNo, amount, transactionMode);
        AccountDetails toAccount = accountDetailsRepository.findById(toAccountNo)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + toAccountNo));
        validateAccountStatus(toAccount);
        toAccount.setBalance(toAccount.getBalance().add(amount));
        accountDetailsRepository.save(toAccount);
        Transaction transaction = new Transaction(
                null,
                toAccount,
                amount,
                TransactionType.DEPOSIT,
                transactionMode,
                toAccount.getBalance());
        transactionRepository.save(transaction);
        emailServices.sendTransactionEmail(toAccount, "Deposit Successful", amount, transactionMode, TransactionType.DEPOSIT);
        return transaction;
    }

    //  Withdraw funds from an account with OTP verification.
    @Transactional
    public Transaction withdraw(String fromAccountNo, BigDecimal amount, TransactionMode transactionMode, String otp) throws InsufficientFundsException {
        logger.info("Initiating withdrawal: fromAccountNo={}, amount={}, transactionMode={}", fromAccountNo, amount, transactionMode);
        AccountDetails fromAccount = accountDetailsRepository.findById(fromAccountNo)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + fromAccountNo));
        validateAccountStatus(fromAccount);
        validateOtpBeforeTransaction(fromAccount, otp);
        BigDecimal remainingBalance = fromAccount.getBalance().subtract(amount);
        if (remainingBalance.compareTo(MINIMUM_BALANCE) < 0) {
            emailServices.sendMinimumBalanceAlert(fromAccount);
            throw new InsufficientFundsException("Transaction failed: Maintaining a minimum balance of ₹5000 is required.");
        }
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        accountDetailsRepository.save(fromAccount);
        Transaction transaction = new Transaction(
                fromAccount,
                null,
                amount,
                TransactionType.WITHDRAWAL,
                transactionMode,
                fromAccount.getBalance());
        transactionRepository.save(transaction);
        emailServices.sendTransactionEmail(fromAccount, "Withdrawal Successful", amount, transactionMode, TransactionType.WITHDRAWAL);
        return transaction;
    }

    //  Transfer funds between two accounts with OTP verification.
    @Transactional
    public Transaction transfer(String fromAccountNo, String toAccountNo, BigDecimal amount, TransactionMode transactionMode, String otp) throws InsufficientFundsException {
        logger.info("Initiating transfer: fromAccountNo={}, toAccountNo={}, amount={}, transactionMode={}",
                fromAccountNo, toAccountNo, amount, transactionMode);
        AccountDetails fromAccount = accountDetailsRepository.findById(fromAccountNo)
                .orElseThrow(() -> new AccountNotFoundException("From account not found: " + fromAccountNo));
        AccountDetails toAccount = accountDetailsRepository.findById(toAccountNo)
                .orElseThrow(() -> new AccountNotFoundException("To account not found: " + toAccountNo));
        validateAccountStatus(fromAccount);
        validateAccountStatus(toAccount);
        validateOtpBeforeTransaction(fromAccount, otp);
        BigDecimal remainingBalance = fromAccount.getBalance().subtract(amount);
        if (remainingBalance.compareTo(MINIMUM_BALANCE) < 0) {
            emailServices.sendMinimumBalanceAlert(fromAccount);
            throw new InsufficientFundsException("Transaction failed: Maintaining a minimum balance of ₹5000 is required.");
        }
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));
        accountDetailsRepository.save(fromAccount);
        accountDetailsRepository.save(toAccount);
        Transaction transaction = new Transaction(
                fromAccount,
                toAccount,
                amount,
                TransactionType.TRANSFER,
                transactionMode,
                fromAccount.getBalance());
        transactionRepository.save(transaction);
        emailServices.sendTransactionEmail(fromAccount, "Funds Transferred", amount, transactionMode, TransactionType.TRANSFER);
        emailServices.sendTransactionEmail(toAccount, "Funds Received", amount, transactionMode, TransactionType.TRANSFER);
        return transaction;
    }

    //  Validates OTP before processing sensitive transactions.
    public void validateOtpBeforeTransaction(AccountDetails account, String otp) {
        if (account.getCustomer() == null || account.getCustomer().getEmail() == null) {
            throw new RuntimeException("Email not found for OTP validation.");
        }
        String email = account.getCustomer().getEmail();
        if (!emailServices.validateOtp(email, otp)) {
            throw new RuntimeException("Invalid OTP! Transaction canceled.");
        }
    }

//    @Transactional
//    public Transaction withdrawUsingATM(String cardNumber, String pin, BigDecimal amount, String otp)
//            throws InsufficientFundsException {
//
//        Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);
//
//        ATMCard atmCard = atmCardRepository.findByCardNumber(cardNumber)
//                .orElseThrow(() -> {
//                    logger.warn("ATM Card not found: {}", cardNumber);
//                    return new RuntimeException("ATM Card not found!");
//                });
//
//        if (!atmCard.getIsActive()) {
//            logger.warn("Blocked ATM card attempted: {}", cardNumber);
//            throw new RuntimeException("ATM Card is blocked. Please contact the bank.");
//        }
//
//        if (!atmCard.getPinChanged()) {
//            sendChangePinEmail(atmCard);
//            logger.warn("ATM card {} still using default PIN.", cardNumber);
//            throw new RuntimeException("Transaction blocked! Please change your default ATM PIN before proceeding.");
//        }
//
//        if (!passwordEncoder.matches(pin, atmCard.getHashedPin())) {
//            // ❗ Separate transactional call to ensure DB update even if exception occurs
//            atmCardService.updateIncorrectAttemptsAndStatus(atmCard);
//
//            if (!atmCard.getIsActive()) {
//                sendCardBlockedEmail(atmCard);
//                logger.error("ATM card {} blocked after 3 incorrect attempts.", cardNumber);
//                throw new RuntimeException("ATM Card has been blocked due to 3 incorrect PIN attempts.");
//            }
//
//            int remainingAttempts = 3 - atmCard.getIncorrectAttempts();
//            logger.warn("Incorrect PIN for ATM card {}. Attempts left: {}", cardNumber, remainingAttempts);
//            throw new RuntimeException("Incorrect ATM PIN! Attempts left: " + remainingAttempts);
//        }
//
//        // Correct PIN: reset incorrectAttempts
//        if (atmCard.getIncorrectAttempts() > 0) {
//            logger.info("Correct PIN entered after {} incorrect attempts for card {}", atmCard.getIncorrectAttempts(), cardNumber);
//            atmCardService.resetIncorrectAttempts(atmCard);
//        }
//
//        AccountDetails fromAccount = atmCard.getAccount();
//        validateAccountStatus(fromAccount);
//        validateOtpBeforeTransaction(fromAccount, otp);
//
//        BigDecimal remainingBalance = fromAccount.getBalance().subtract(amount);
//        if (remainingBalance.compareTo(MINIMUM_BALANCE) < 0) {
//            emailServices.sendMinimumBalanceAlert(fromAccount);
//            throw new InsufficientFundsException("Minimum balance of ₹5000 is required.");
//        }
//
//        fromAccount.setBalance(remainingBalance);
//        accountDetailsRepository.save(fromAccount);
//
//        Transaction transaction = new Transaction(
//                fromAccount, null, amount, TransactionType.WITHDRAWAL, TransactionMode.ATM, remainingBalance
//        );
//        transactionRepository.save(transaction);
//
//        emailServices.sendTransactionEmail(
//                fromAccount, "ATM Withdrawal Successful", amount, TransactionMode.ATM, TransactionType.WITHDRAWAL
//        );
//
//        logger.info("ATM withdrawal ₹{} successful for card {}. New balance: ₹{}", amount, cardNumber, remainingBalance);
//        return transaction;
//    }
@Transactional
public ATMTransactionDTO withdrawUsingATM(String cardNumber,
                                          String pin,
                                          BigDecimal amount,
                                          String otp) throws InsufficientFundsException {

    Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    ATMCard atmCard = atmCardRepository.findByCardNumber(cardNumber)
            .orElseThrow(() -> {
                logger.warn("ATM Card not found: {}", cardNumber);
                return new RuntimeException("ATM Card not found!");
            });

    if (!atmCard.getIsActive()) {
        logger.warn("Blocked ATM card attempted: {}", cardNumber);
        throw new RuntimeException("ATM Card is blocked. Please contact the bank.");
    }

    if (!atmCard.getPinChanged()) {
        sendChangePinEmail(atmCard);
        logger.warn("ATM card {} still using default PIN.", cardNumber);
        throw new RuntimeException("Transaction blocked! Please change your default ATM PIN before proceeding.");
    }

    if (!passwordEncoder.matches(pin, atmCard.getHashedPin())) {
        atmCardService.updateIncorrectAttemptsAndStatus(atmCard);

        if (!atmCard.getIsActive()) {
            sendCardBlockedEmail(atmCard);
            logger.error("ATM card {} blocked after 3 incorrect attempts.", cardNumber);
            throw new RuntimeException("ATM Card has been blocked due to 3 incorrect PIN attempts.");
        }

        int remainingAttempts = 3 - atmCard.getIncorrectAttempts();
        logger.warn("Incorrect PIN for ATM card {}. Attempts left: {}", cardNumber, remainingAttempts);
        throw new RuntimeException("Incorrect ATM PIN! Attempts left: " + remainingAttempts);
    }

    if (atmCard.getIncorrectAttempts() > 0) {
        logger.info("Correct PIN entered after {} incorrect attempts for card {}", atmCard.getIncorrectAttempts(), cardNumber);
        atmCardService.resetIncorrectAttempts(atmCard);
    }

    AccountDetails fromAccount = atmCard.getAccount();
    validateAccountStatus(fromAccount);
    validateOtpBeforeTransaction(fromAccount, otp);

    BigDecimal remainingBalance = fromAccount.getBalance().subtract(amount);
    if (remainingBalance.compareTo(MINIMUM_BALANCE) < 0) {
        emailServices.sendMinimumBalanceAlert(fromAccount);
        throw new InsufficientFundsException("Minimum balance of ₹5000 is required.");
    }

    // Update and save new balance
    fromAccount.setBalance(remainingBalance);
    accountDetailsRepository.save(fromAccount);

    // Persist transaction
    Transaction transaction = new Transaction(
            fromAccount,
            null,
            amount,
            TransactionType.WITHDRAWAL,
            TransactionMode.ATM,
            remainingBalance
    );
    transactionRepository.save(transaction);

    emailServices.sendTransactionEmail(
            fromAccount,
            "ATM Withdrawal Successful",
            amount,
            TransactionMode.ATM,
            TransactionType.WITHDRAWAL
    );

    logger.info("ATM withdrawal ₹{} successful for card {}. New balance: ₹{}", amount, cardNumber, remainingBalance);

    // Build and return DTO
    return ATMTransactionDTO.builder()
            .transactionId(transaction.getTransactionId().toString())
            .fromAccountNo(fromAccount.getAccountNo())
//            .toAccountNo(null)
            .amount(amount)
            .transactionMode(transaction.getTransactionMode().name())
            .updatedBalance(remainingBalance)
            .build();
}

    //  Send mail to change pin
    public void sendChangePinEmail(ATMCard atmCard) {
        if (atmCard.getCustomer() == null || atmCard.getCustomer().getEmail() == null) {
            logger.warn("Cannot send PIN change reminder. No email found for ATM Card: {}", atmCard.getCardNumber());
            return;
        }
        emailServices.sendChangePinEmail(
                atmCard.getCustomer().getEmail(),
                atmCard.getCustomer().getFullName(),
                atmCard.getCardNumber()
        );
        logger.info("PIN change reminder sent to {}", atmCard.getCustomer().getEmail());
    }

    //  Mail to send block card
    public void sendCardBlockedEmail(ATMCard atmCard) {
        if (atmCard.getCustomer() == null || atmCard.getCustomer().getEmail() == null) {
            logger.warn("Cannot send ATM card blocked email. No email found for ATM Card: {}", atmCard.getCardNumber());
            return;
        }
        emailServices.sendCardBlockedEmail(
                atmCard.getCustomer().getEmail(),
                atmCard.getCustomer().getFullName(),
                atmCard.getCardNumber()
        );
        logger.info("ATM Card blocked alert sent to {}", atmCard.getCustomer().getEmail());
    }

    @Override
    public void sendOtpForAtmCard(String cardNumber) {
        Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);
        ATMCard card = atmCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> {
                    logger.warn("ATM card not found for card number: {}", cardNumber);
                    return new RuntimeException("ATM card not found.");
                });
        AccountDetails account = card.getAccount();
        if (account == null) {
            logger.error("No account linked with ATM card: {}", cardNumber);
            throw new RuntimeException("No account linked to this ATM card.");
        }
        logger.info("Sending OTP for ATM card: {}, linked account: {}", cardNumber, account.getAccountNo());
        sendTransactionOtp(account.getAccountNo()); // Reuse existing method
    }

    @Transactional
    public List<Transaction> getRecentTransactionsByCustomerId(String customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with ID: " + customerId));

        return transactionRepository.findByFromAccount_CustomerOrToAccount_CustomerOrderByTransactionDateDesc(
                customer, customer);
    }


}