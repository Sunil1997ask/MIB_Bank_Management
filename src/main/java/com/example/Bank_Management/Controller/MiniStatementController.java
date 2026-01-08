package com.example.Bank_Management.Controller;

import com.example.Bank_Management.Service.MiniStatementService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/ministatement")
public class MiniStatementController {

    private final MiniStatementService miniStatementService;
    @Autowired
    private MiniStatementController(MiniStatementService miniStatementService){
        this.miniStatementService = miniStatementService;
    }

    // Customer requests mini statement
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("/request/{customerId}")
    public ResponseEntity<String> requestMiniStatement(@PathVariable String customerId) {
        try {
            String response = miniStatementService.requestMiniStatement(customerId);
            return ResponseEntity.ok(response);
        } catch (MessagingException e) {
            return ResponseEntity.internalServerError().body("Failed to send notification to the bank.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while processing the request.");
        }
    }

    // Bank manager approves request and sends mini statement
    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @PostMapping("/approve/{requestId}")
    public ResponseEntity<String> approveMiniStatement(@PathVariable Long requestId) {
        try {
            String response = miniStatementService.approveAndSendMiniStatement(requestId);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error generating mini statement PDF.");
        } catch (MessagingException e) {
            return ResponseEntity.internalServerError().body("Failed to send mini statement email.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while processing the request.");
        }
    }
}
