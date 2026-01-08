package com.example.Bank_Management.Repository;

import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Entity.Transaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findByFromAccount_CustomerOrToAccount_CustomerOrderByTransactionDateDesc
            (Customer customer, Customer customer2, Pageable pageable);

    List<Transaction> findByFromAccount_CustomerOrToAccount_CustomerOrderByTransactionDateDesc
            (Customer customer, Customer customer2);
}
