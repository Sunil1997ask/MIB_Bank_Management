package com.example.Bank_Management.Service;

import com.example.Bank_Management.DTO.CustomerDTO;
import com.example.Bank_Management.DTO.RoleApprovalRequestDTO;
import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Entity.Role;
import com.example.Bank_Management.Entity.RoleApprovalRequest;
import jakarta.validation.Valid;
import java.util.*;

public interface CustomerService {
    CustomerDTO registerCustomer(@Valid Customer customer, String roleName, String otp);
    void validatePan(Customer customer);
    String requestRoleUpdate(String email, String roleName);
    String approveRole(Long requestId);
    String rejectRole(Long requestId);
    String generateCustomerId();
    List<CustomerDTO> getAllCustomers();
    List<RoleApprovalRequestDTO> getAllRoleRequest();
    CustomerDTO getCustomerById(String customerId);
    Customer getCustomerByUsername(String username);
    CustomerDTO updateCustomer(String customerId, Customer customerDetails);
    String generateOtp();
    boolean deleteCustomer(String customerId);
    boolean isValidEmail(String email);
    String resetPassword(String email, String otp, String newPassword);
}