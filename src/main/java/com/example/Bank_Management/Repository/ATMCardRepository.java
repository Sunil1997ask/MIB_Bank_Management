package com.example.Bank_Management.Repository;

import com.example.Bank_Management.Entity.ATMCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ATMCardRepository extends JpaRepository<ATMCard, Long> {
    Optional<ATMCard> findByCardNumber(String cardNumber);
    Optional<ATMCard> findByCustomer_CustomerId(String customerId);
}
