package com.example.Bank_Management.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleApprovalRequestDTO {

    private Long requestId;
    private String customerFullName;
    private String requestedRole;
    private String status;
    private LocalDateTime requestedAt;
    private LocalDateTime expirationTime;
}
