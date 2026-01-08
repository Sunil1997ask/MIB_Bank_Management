package com.example.Bank_Management.Repository;

import com.example.Bank_Management.Entity.RoleApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RoleApprovalRequestRepository extends JpaRepository<RoleApprovalRequest, Long> {
    List<RoleApprovalRequest> findByStatus(String status);
    List<RoleApprovalRequest> findByStatusAndExpirationTimeBefore(String status, LocalDateTime currentTime);
}
