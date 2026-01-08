package com.example.Bank_Management.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RoleApprovalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "requested_role_id", nullable = false)
    private Role requestedRole;

    private String status;
    private LocalDateTime requestTime;
    private LocalDateTime expirationTime;

    public void setId(Long id) {
        this.id = id;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setRequestedRole(Role requestedRole) {
        this.requestedRole = requestedRole;
    }

    public LocalDateTime getRequestTime() {
        return requestTime;
    }

    public void setRequestTime(LocalDateTime requestTime) {
        this.requestTime = requestTime;
    }

    public void setExpirationTime(LocalDateTime expirationTime) {
        this.expirationTime = expirationTime;
    }

    public RoleApprovalRequest() {}

    public RoleApprovalRequest(Customer customer, Role requestedRole, LocalDateTime requestTime, LocalDateTime expirationTime) {
        this.customer = customer;
        this.requestedRole = requestedRole;
        this.status = "PENDING";
        this.requestTime = requestTime;
        this.expirationTime = expirationTime;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Role getRequestedRole() { return requestedRole; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getExpirationTime() { return expirationTime; }
}
