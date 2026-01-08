package com.example.Bank_Management.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerDTO {
    private String customerId;
    private String fullName;
    private String mobileNo;
    private String email;
    private String panNo;
    private LocalDate dob;
    private String gender;
    private String address;
    private String userName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String roleName;
    @JsonProperty("accountStatus")
    private String accountStatus;
}
