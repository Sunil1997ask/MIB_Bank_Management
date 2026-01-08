package com.example.Bank_Management.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class MiniStatementRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private boolean approved = false;

    private LocalDateTime requestDate = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public MiniStatementRequest(Long id, Customer customer, boolean approved, LocalDateTime requestDate) {
        this.id = id;
        this.customer = customer;
        this.approved = approved;
        this.requestDate = requestDate;
    }

    public MiniStatementRequest() {
    }
}
