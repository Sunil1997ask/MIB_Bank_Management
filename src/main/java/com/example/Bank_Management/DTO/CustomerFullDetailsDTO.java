package com.example.Bank_Management.DTO;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerFullDetailsDTO {
        private String customerId;
        private String fullName;
        private String email;
        private String accountStatus;
        private List<AccountDTO> accounts;
}
