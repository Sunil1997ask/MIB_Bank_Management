package com.example.Bank_Management.Repository;

import com.example.Bank_Management.Entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,String> {
    Optional<Customer> findByUserName(String userName);
    Optional<Customer> findByEmail(String email);
}