package com.example.Bank_Management.Controller;

import com.example.Bank_Management.DTO.CustomerDTO;
import com.example.Bank_Management.DTO.RoleApprovalRequestDTO;
import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Service.EmailServices;
import com.example.Bank_Management.ServiceImpl.CustomerServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private final CustomerServiceImpl customerService;

    @Autowired
    private EmailServices emailService;

    public CustomerController(CustomerServiceImpl customerService) {
        this.customerService = customerService;
    }

    //Send OTP to Customer Email
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) {
        try {
            logger.info("OTP request received for email: {}", email);
//            String response = customerService.sendOtp(email);
            String response = emailService.sendOtp(email);
            return ResponseEntity.ok("OTP sent successfully to " + email);
        } catch (Exception e) {
            logger.error("Failed to send OTP to {}: {}", email, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to send OTP: " + e.getMessage());
        }
    }

    //Register Customer
    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody Customer customer,
                                              @RequestParam(required = false, defaultValue = "CUSTOMER") String roleName,
                                              @RequestParam String otp) {
        try {
            logger.info("Customer registration request received for email: {}", customer.getEmail());
            CustomerDTO registeredCustomer = customerService.registerCustomer(customer, roleName, otp);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredCustomer);
        } catch (Exception e) {
            logger.error("Customer registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Registration failed: " + e.getMessage());
        }
    }

    //Get Customer by ID (Role-Based Access Control)
    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_BANK_STAFF', 'ROLE_BANK_MANAGER')")
    @GetMapping("/getCustomer/{customerId}")
    public ResponseEntity<?> getCustomerById(@PathVariable String customerId, Authentication authentication) {
        String loggedInUsername = authentication.getName();
        Customer loggedInCustomer = customerService.getCustomerByUsername(loggedInUsername);
        boolean isAuthorized = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_BANK_STAFF") || auth.getAuthority().equals("ROLE_BANK_MANAGER"));
        if (isAuthorized || (loggedInCustomer != null && loggedInCustomer.getCustomerId().equals(customerId))) {
            return ResponseEntity.ok(customerService.getCustomerById(customerId));
        }
        logger.warn("Unauthorized access attempt by {}", loggedInUsername);
        emailService.sendUnauthorizedAccessAlert(loggedInCustomer.getEmail(), loggedInCustomer.getFullName());
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Unauthorized access");
        errorResponse.put("message", "You are not allowed to access this customer's details.");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    //Delete Customer (Only Bank Manager)
    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @DeleteMapping("/delete/{customerId}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String customerId) {
        boolean isDeleted = customerService.deleteCustomer(customerId);
        return isDeleted ? ResponseEntity.ok("Customer deleted successfully.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
    }

    //Request Role Update (Only Customers)
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PostMapping("/request-role-update")
    public ResponseEntity<String> requestRoleUpdate(@RequestParam String email, @RequestParam String roleName) {
        return ResponseEntity.ok(customerService.requestRoleUpdate(email, roleName));
    }

    //Update Customer Details (Role-Based Access)
    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_BANK_STAFF', 'ROLE_BANK_MANAGER')")
    @PutMapping("/update/{customerId}")
    public ResponseEntity<?> updateCustomer(@PathVariable String customerId,
                                            @RequestBody Customer customerDetails,
                                            Authentication authentication) {
        String loggedInUsername = authentication.getName();
        Customer loggedInCustomer = customerService.getCustomerByUsername(loggedInUsername);
        boolean isAuthorized = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_BANK_STAFF") || auth.getAuthority().equals("ROLE_BANK_MANAGER"));
        if (isAuthorized || (loggedInCustomer != null && loggedInCustomer.getCustomerId().equals(customerId))) {
            return ResponseEntity.ok(customerService.updateCustomer(customerId, customerDetails));
        }
        logger.warn("Unauthorized update attempt by {}", loggedInUsername);
        emailService.sendUnauthorizedUpdateAlert(loggedInCustomer.getEmail(), loggedInCustomer.getFullName());
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Unauthorized access");
        errorResponse.put("message", "You are not allowed to update this customer's details.");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    //Get All Customers (Only Bank Manager)
    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @GetMapping("/getAllCustomer")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        List<CustomerDTO> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/role-requests/pending")
    public ResponseEntity<List<RoleApprovalRequestDTO>> getAllRoleRequest(){
        List<RoleApprovalRequestDTO> roleApprovalRequestDTO = customerService.getAllRoleRequest();
        return ResponseEntity.ok(roleApprovalRequestDTO);
    }

    //Approve Role Request (Only Bank Manager)
    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @PutMapping("/approve-role/{requestId}")
    public ResponseEntity<String> approveRole(@PathVariable Long requestId) {
        try {
            return ResponseEntity.ok(customerService.approveRole(requestId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Role approval failed: " + e.getMessage());
        }
    }

    // Reject Role Request (Only Bank Manager)
    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @PutMapping("/reject-role/{requestId}")
    public ResponseEntity<String> rejectRole(@PathVariable Long requestId) {
        try {
            return ResponseEntity.ok(customerService.rejectRole(requestId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Role rejection failed: " + e.getMessage());
        }
    }

    // Reactivate Customer (Only Bank Manager)
    @PreAuthorize("hasAuthority('ROLE_BANK_MANAGER')")
    @PutMapping("/reactivate/{customerId}")
    public ResponseEntity<String> acceptReactivationRequest(@PathVariable String customerId) {
        try {
            return ResponseEntity.ok(customerService.acceptDeactivationRequest(customerId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing request: " + e.getMessage());
        }
    }

    // Send OTP to reset password (same method can be reused or specialized)
//    @PostMapping("/forgot-password/send-otp")
//    public ResponseEntity<String> sendOtpForReset(@RequestParam String email) {
//        try {
//            logger.info("Sending OTP for password reset to email: {}", email);
//            String response = customerService.sendOtp(email);
//            return ResponseEntity.ok("OTP sent to " + email);
//        } catch (Exception e) {
//            logger.error("Failed to send OTP for reset: {}", e.getMessage());
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to send OTP: " + e.getMessage());
//        }
//    }
//
//    // Reset password after verifying OTP
//    @PutMapping("/reset-password")
//    public ResponseEntity<String> resetPassword(
//            @RequestParam String email,
//            @RequestParam String otp,
//            @RequestParam String newPassword) {
//        try {
//            logger.info("Password reset request received for email: {}", email);
//            String result = customerService.resetPassword(email, otp, newPassword);
//            return ResponseEntity.ok(result);
//        } catch (Exception e) {
//            logger.error("Password reset failed for {}: {}", email, e.getMessage());
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Password reset failed: " + e.getMessage());
//        }
//    }
    @PutMapping("/reset-password")
    public ResponseEntity<String> handleResetPassword(
            @RequestParam String email,
            @RequestParam(required = false) String otp,
            @RequestParam(required = false) String newPassword) {

        logger.info("Handling password reset for email: {}", email);

        try {
            // If OTP not provided, just send it
            if (otp == null || otp.trim().isEmpty()) {
                logger.info("No OTP provided, sending OTP to email: {}", email);
                String response = customerService.sendOtp(email);
                return ResponseEntity.ok("OTP sent to " + email);
            }

            // If OTP is provided, proceed with reset
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("New password is required to reset");
            }

            String result = customerService.resetPassword(email, otp, newPassword);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            logger.error("Error handling password reset: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
        }
    }


}
