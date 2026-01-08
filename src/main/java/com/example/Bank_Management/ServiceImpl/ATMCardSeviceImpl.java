package com.example.Bank_Management.ServiceImpl;

import com.example.Bank_Management.Entity.ATMCard;
import com.example.Bank_Management.Entity.AccountDetails;
import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Repository.ATMCardRepository;
import com.example.Bank_Management.Service.ATMCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class ATMCardSeviceImpl implements ATMCardService {

    private final ATMCardRepository atmCardRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ATMCardSeviceImpl(ATMCardRepository atmCardRepository,PasswordEncoder passwordEncoder){
        this.atmCardRepository = atmCardRepository;
        this.passwordEncoder = passwordEncoder;

    }

    @Value("${bank.management.default-pin}")
    private String defaultPin;


    public ATMCard createATMCard(AccountDetails account, Customer customer) {
        ATMCard atmCard = new ATMCard();
        atmCard.setCardNumber(generateATMCardNumber());
        atmCard.setHashedPin(passwordEncoder.encode(defaultPin));
        atmCard.setExpiryDate(LocalDate.now().plusYears(5));
        atmCard.setIsActive(true);
        atmCard.setPinChanged(false);
        atmCard.setCustomer(customer);
        atmCard.setAccount(account);
        return atmCardRepository.save(atmCard);
    }

    public String changeATMPin(String cardNumber, String oldPin, String newPin) {
        Optional<ATMCard> atmCardOptional = atmCardRepository.findByCardNumber(cardNumber);
        if (atmCardOptional.isEmpty()) {
            return "ATM Card not found!";
        }
        ATMCard atmCard = atmCardOptional.get();
        if (!passwordEncoder.matches(oldPin, atmCard.getHashedPin())) {
            return "Incorrect old PIN!";
        }
        String hashedNewPin = passwordEncoder.encode(newPin);
        atmCard.setHashedPin(hashedNewPin);
        if (!atmCard.getPinChanged()) {
            atmCard.setPinChanged(true);
        }
        atmCardRepository.save(atmCard);
        return "ATM PIN changed successfully!";
    }

    public String generateATMCardNumber() {
        SecureRandom random = new SecureRandom();
        StringBuilder cardNumber = new StringBuilder("6070");
        for (int i = 0; i < 12; i++) { // Generate remaining 12 digits
            cardNumber.append(random.nextInt(10));
        }
        return cardNumber.toString();
    }

    public boolean isPinChanged(String cardNumber) {
        Optional<ATMCard> atmCardOptional = atmCardRepository.findByCardNumber(cardNumber);
        return atmCardOptional.map(ATMCard::getPinChanged).orElse(false);
    }

    public boolean isTransactionAllowed(String cardNumber) {
        Optional<ATMCard> atmCardOptional = atmCardRepository.findByCardNumber(cardNumber);
        return atmCardOptional.map(ATMCard::getPinChanged).orElse(false);
    }

    public Optional<ATMCard> getATMCardByNumber(String cardNumber) {
        return atmCardRepository.findByCardNumber(cardNumber);
    }

    public String activateATMCard(String cardNumber) {
        ATMCard atmCard = atmCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("ATM Card not found!"));
        if (atmCard.getIsActive()) {
            return "ATM Card is already active.";
        }
        atmCard.setIsActive(true);
        atmCard.setIncorrectAttempts(0);
        atmCardRepository.save(atmCard);
        return "ATM Card has been successfully reactivated.";
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateIncorrectAttemptsAndStatus(ATMCard atmCard) {
        atmCard.setIncorrectAttempts(atmCard.getIncorrectAttempts() + 1);
        if (atmCard.getIncorrectAttempts() >= 3) {
            atmCard.setIsActive(false); // block card
        }
        atmCardRepository.save(atmCard); // persist changes immediately
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void resetIncorrectAttempts(ATMCard atmCard) {
        atmCard.setIncorrectAttempts(0);
        atmCardRepository.save(atmCard); // reset count
    }
}