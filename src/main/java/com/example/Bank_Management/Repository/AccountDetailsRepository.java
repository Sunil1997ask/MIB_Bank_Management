package com.example.Bank_Management.Repository;

import com.example.Bank_Management.Entity.AccountDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountDetailsRepository extends JpaRepository<AccountDetails, String> {
    List<AccountDetails> findByCustomerCustomerId(String customerId);
    Optional<AccountDetails> findByCustomer_CustomerId(String customerId);
}