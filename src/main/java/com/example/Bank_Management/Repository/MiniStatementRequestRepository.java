package com.example.Bank_Management.Repository;

import com.example.Bank_Management.Entity.MiniStatementRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MiniStatementRequestRepository extends JpaRepository<MiniStatementRequest, Long> {
    List<MiniStatementRequest> findByApprovedFalse();
}
