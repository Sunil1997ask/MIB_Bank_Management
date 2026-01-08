package com.example.Bank_Management.Service;

import com.example.Bank_Management.Entity.ATMCard;
import com.example.Bank_Management.Entity.AccountDetails;
import com.example.Bank_Management.Entity.Customer;
import java.util.Optional;

public interface ATMCardService {
    ATMCard createATMCard(AccountDetails acount, Customer customer);
    String changeATMPin(String cardNumber, String oldPin, String newPin);
    String generateATMCardNumber();
    boolean isPinChanged(String cardNumber);
    boolean isTransactionAllowed(String cardNumber);
    Optional<ATMCard> getATMCardByNumber(String cardNumber);
    String activateATMCard(String cardNumber);
    void resetIncorrectAttempts(ATMCard atmCard);
    void updateIncorrectAttemptsAndStatus(ATMCard atmCard);
}
