package com.example.Bank_Management.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@Entity
public class Customer {

    @Id
    private String customerId;

    @NotNull
    private String fullName;

    @NotNull
    @Pattern(
            regexp = "^[6-9]\\d{9}$",
            message = "Invalid mobile number. Must start with 6-9 and have 10 digits."
    )
    @Column(unique = true, length = 10)
    private String mobileNo;

    @NotNull
    @Pattern(
            regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$",
            message = "Invalid email format"
    )
    @Column(unique = true)
    private String email;

    @NotNull
    @Column(unique = true, length = 10)
    private String panNo;

    private LocalDate dob;

    @NotNull
    private String gender;

    @NotNull
    private String address;

    @NotNull
    @Column(unique = true)
    private String userName;

    @NotNull
    private String password;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @NotNull
    private String accountStatus = "NEED_TO_CREATE";

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @JsonIgnore
    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private ATMCard atmCard;

    public Customer() {
    }
}