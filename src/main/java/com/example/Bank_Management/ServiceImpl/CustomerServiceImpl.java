//package com.example.Bank_Management.ServiceImpl;
//
//import com.example.Bank_Management.DTO.CustomerDTO;
//import com.example.Bank_Management.DTO.RoleApprovalRequestDTO;
//import com.example.Bank_Management.Entity.*;
//import com.example.Bank_Management.Repository.*;
//import com.example.Bank_Management.Service.CustomerService;
//import com.example.Bank_Management.Service.EmailServices;
//import jakarta.transaction.Transactional;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//import java.util.Random;
//import java.util.regex.Pattern;
//import java.util.stream.Collectors;
//
//@Service
//public class CustomerServiceImpl implements CustomerService {
//
//    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);
//
//    private final CustomerRepository customerRepository;
//    private final RoleApprovalRequestRepository roleApprovalRequestRepository;
//    private final RoleRepository roleRepository;
//    private final EmailServices emailServices;
//    private final AccountDetailsRepository accountDetailsRepository;
//    private final PasswordEncoder passwordEncoder;
//    private final ATMCardRepository atmCardRepository;
//    private final JavaMailSender javaMailSender;
//
//    @Autowired
//    public CustomerServiceImpl(CustomerRepository customerRepository,
//                               RoleApprovalRequestRepository roleApprovalRequestRepository,
//                               RoleRepository roleRepository,
//                               EmailServices emailServices,
//                               AccountDetailsRepository accountDetailsRepository,
//                               PasswordEncoder passwordEncoder,
//                               ATMCardRepository atmCardRepository,
//                               JavaMailSender javaMailSender) {
//        this.customerRepository = customerRepository;
//        this.roleApprovalRequestRepository = roleApprovalRequestRepository;
//        this.roleRepository = roleRepository;
//        this.emailServices = emailServices;
//        this.accountDetailsRepository = accountDetailsRepository;
//        this.passwordEncoder = passwordEncoder;
//        this.atmCardRepository = atmCardRepository;
//        this.javaMailSender = javaMailSender;
//    }
//
//    @Value("${customer.account.status.pending}")
//    private String pendingStatus;
//    @Value("${customer.account.status.approval}")
//    private String approvalStatus;
//    @Value("${customer.account.status.created}")
//    private String created;
//    @Value("${customer.account.status.deactivated}")
//    private String deactivated;
//    @Value("${bank.management.email}")
//    private String bankEmail;
//    @Value("${customer.account.status.reject}")
//    private String reject;
//
//
//    @Transactional
//    public CustomerDTO registerCustomer(Customer customer, String roleName, String otp) {
//        String email = customer.getEmail().trim();
//        if (!isValidEmail(email)) {
//            logger.error("Invalid email format in registration: {}", email);
//            throw new IllegalArgumentException("Invalid email address format.");
//        }
//        logger.info("Registering customer: {}", email);
//        if (!emailServices.validateOtp(email, otp)) {
//            logger.warn("Invalid OTP entered for email: {}", email);
//            throw new RuntimeException("Invalid OTP. Please try again.");
//        }
//        validatePan(customer);
//        customer.setCustomerId(generateCustomerId());
//        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
//        Role defaultRole = roleRepository.findByName("ROLE_CUSTOMER")
//                .orElseThrow(() -> {
//                    logger.error("Default role CUSTOMER not found");
//                    return new RuntimeException("Default role CUSTOMER not found");
//                });
//        customer.setRole(defaultRole);
//        logger.info("Assigned default role ROLE_CUSTOMER to {}", email);
//        emailServices.sendRegistrationSuccessEmail(email, customer.getCustomerId());
//        Customer savedCustomer = customerRepository.save(customer);
//        logger.info("Customer registered successfully: {}", savedCustomer.getCustomerId());
//        return convertToCustomerDTO(savedCustomer);
//    }
//
//    private CustomerDTO convertToCustomerDTO(Customer customer) {
//        return new CustomerDTO(
//                customer.getCustomerId(),
//                customer.getFullName(),
//                customer.getMobileNo(),
//                customer.getEmail(),
//                customer.getPanNo(),
//                customer.getDob(),
//                customer.getGender(),
//                customer.getAddress(),
//                customer.getUserName(),
//                customer.getCreatedAt(),
//                customer.getUpdatedAt(),
////                customer.getRole() != null ? customer.getRole().getName() : "ROLE_CUSTOMER",
//                customer.getRole().getName(),
//                customer.getAccountStatus()
//
//        );
//    }
//
//    @Transactional
//    public void validatePan(Customer customer) {
//        String pan = customer.getPanNo();
//        String customerFirstLetter = customer.getFullName().substring(0, 1).toUpperCase();
//        if (!pan.matches("^[A-Z]{4}" + customerFirstLetter + "[0-9]{4}[A-Z]$")) {
//            throw new IllegalArgumentException("Invalid PAN format: The 5th character must match the first letter of the customer's name.");
//        }
//    }
//
//    @Transactional
//    public String sendOtp(String email) {
//        return emailServices.sendOtp(email);
//    }
//
//    @Transactional
//    public String requestRoleUpdate(String email, String roleName) {
//        logger.info("Role update requested for email: {} to role: {}", email, roleName);
//        Customer customer = customerRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("Customer not found"));
//        if (customer.getRole().getName().equals(roleName)) {
//            logger.warn("Customer {} already has the requested role: {}", email, roleName);
//            return "You already have the requested role.";
//        }
//        Role requestedRole = roleRepository.findByName(roleName)
//                .orElseThrow(() -> new RuntimeException("Role not found"));
//        RoleApprovalRequest request = new RoleApprovalRequest(customer, requestedRole, LocalDateTime.now(), LocalDateTime.now().plusHours(24));
//        request.setStatus(pendingStatus);
//        roleApprovalRequestRepository.save(request);
//        String bankManagerEmail = bankEmail;
//        emailServices.sendRoleUpdateRequestEmail(bankManagerEmail, customer.getFullName(), customer.getEmail(), roleName);
//        logger.info("Role update request submitted for email: {}", email);
//        return "Role update request submitted. Awaiting approval.";
//    }
//
//    @Transactional
//    public String approveRole(Long requestId) {
//        logger.info("Approving role request ID: {}", requestId);
//        RoleApprovalRequest request = roleApprovalRequestRepository.findById(requestId)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        if (!pendingStatus.equals(request.getStatus())) {
//            logger.warn("Request ID {} has already been processed.", requestId);
//            return "Request has already been processed.";
//        }
//        Customer customer = request.getCustomer();
//        customer.setRole(request.getRequestedRole());
//        customerRepository.save(customer);
//        request.setStatus(approvalStatus);
//        roleApprovalRequestRepository.save(request);
//        emailServices.sendRoleApprovalEmail(customer.getEmail(), customer.getFullName(), request.getRequestedRole().getName());
//        logger.info("Role request ID {} approved successfully and email notification sent.", requestId);
//        return "Role approved successfully!";
//    }
//
//    @Transactional
//    public String rejectRole(Long requestId) {
//        logger.info("Rejecting role request ID: {}", requestId);
//        RoleApprovalRequest request = roleApprovalRequestRepository.findById(requestId)
//                .orElseThrow(() -> new RuntimeException("Request not found"));
//        if (!pendingStatus.equals(request.getStatus())) {
//            logger.warn("Request ID {} has already been processed.", requestId);
//            return "Request has already been processed.";
//        }
//        request.setStatus(reject);
//        roleApprovalRequestRepository.save(request);
//        Customer customer = request.getCustomer();
//        emailServices.sendRoleRejectionEmail(customer.getEmail(), customer.getFullName(), request.getRequestedRole().getName());
//        logger.info("Role request ID {} rejected successfully and email notification sent.", requestId);
//        return "Role rejected successfully!";
//    }
//
//    @Transactional
//    public String generateOtp() {
//        return String.format("%06d", new Random().nextInt(1000000));
//    }
//
//    // Generate unique customer ID
//    public String generateCustomerId() {
//        return "CUS" + String.format("%05d", new Random().nextInt(100000));
//    }
//
//    // Get all customers
//    public List<CustomerDTO> getAllCustomers() {
//        return customerRepository.findAll().stream()
//                .map(this::convertToCustomerDTO)
//                .collect(Collectors.toList());
//    }
//
//    public List<RoleApprovalRequestDTO> getAllRoleRequest(){
//        List<RoleApprovalRequest> requests = roleApprovalRequestRepository.findByStatus(pendingStatus);
//        return requests.stream()
//                .map(req -> new RoleApprovalRequestDTO(
//                        req.getId(),
//                        req.getCustomer().getFullName(),
//                        req.getCustomer().getEmail(),
//                        req.getStatus(),
//                        req.getRequestTime(),
//                        req.getExpirationTime()
//                ))
//                .collect(Collectors.toList());
//    }
//
//    // Get a customer by ID
//    public CustomerDTO getCustomerById(String customerId) {
//        logger.info("Retrieving customer details for customer ID: {}", customerId);
//        Customer customer = customerRepository.findById(customerId)
//                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
//        return convertToCustomerDTO(customer);
//    }
//
//    public Customer getCustomerByUsername(String username) {
//        return customerRepository.findByUserName(username)
//                .orElseThrow(() -> new RuntimeException("Customer not found with username: " + username));
//    }
//
//    @Transactional
//    public CustomerDTO updateCustomer(String customerId, Customer customerDetails) {
//        logger.info("Updating customer details for customer ID: {}", customerId);
//        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
//        if (optionalCustomer.isPresent()) {
//            Customer existingCustomer = optionalCustomer.get();
//            if (customerDetails.getFullName() != null) {
//                existingCustomer.setFullName(customerDetails.getFullName());
//            }
//            if (customerDetails.getMobileNo() != null) {
//                existingCustomer.setMobileNo(customerDetails.getMobileNo());
//            }
//            if (customerDetails.getEmail() != null) {
//                existingCustomer.setEmail(customerDetails.getEmail());
//            }
//            if (customerDetails.getPanNo() != null) {
//                existingCustomer.setPanNo(customerDetails.getPanNo());
//            }
//            if (customerDetails.getDob() != null) {
//                existingCustomer.setDob(customerDetails.getDob());
//            }
//            if (customerDetails.getGender() != null) {
//                existingCustomer.setGender(customerDetails.getGender());
//            }
//            if (customerDetails.getAddress() != null) {
//                existingCustomer.setAddress(customerDetails.getAddress());
//            }
//            if (customerDetails.getUserName() != null) {
//                existingCustomer.setUserName(customerDetails.getUserName());
//            }
//            if (customerDetails.getPassword() != null && !customerDetails.getPassword().isEmpty()) {
//                existingCustomer.setPassword(passwordEncoder.encode(customerDetails.getPassword()));
//            }
//            logger.info("Customer details updated successfully for customer ID: {}", customerId);
//            customerRepository.save(existingCustomer);
//            return convertToCustomerDTO(existingCustomer);
//        } else {
//            logger.error("Customer not found with ID: {}", customerId);
//            throw new RuntimeException("Customer not found with ID: " + customerId);
//        }
//    }
//
//    @Transactional
//    public boolean deleteCustomer(String customerId) {
//        logger.info("Attempting to delete customer with ID: {}", customerId);
//        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
//        if (optionalCustomer.isPresent()) {
//            Customer customer = optionalCustomer.get();
//            if (created.equals(customer.getAccountStatus()) && customer.getAtmCard() != null) {
//                logger.info("Customer has an account and ATM card. Deactivating...");
//                deactivateCustomer(customer);
//                emailServices.sendEmail(customer);
//                logger.info("Customer with ID: {} has been deactivated successfully.", customerId);
//                return true;
//            } else {
//                logger.info("Customer has no associated account or ATM card. Deleting permanently...");
//                emailServices.sendEmail(customer);
//                customerRepository.delete(customer);
//                logger.info("Customer with ID: {} has been permanently deleted.", customerId);
//                return true;
//            }
//        } else {
//            logger.warn("Customer with ID: {} not found.", customerId);
//            throw new RuntimeException("Customer not found with ID: " + customerId);
//        }
//    }
//
//    private void deactivateCustomer(Customer customer) {
//        logger.debug("Deactivating customer, account, and ATM card for customer ID: {}", customer.getCustomerId());
//        customer.setAccountStatus(deactivated);
//        if (customer.getAtmCard() != null) {
//            ATMCard atmCard = customer.getAtmCard();
//            atmCard.setIsActive(false);
//            atmCardRepository.save(atmCard);
//            logger.debug("ATM card deactivated for customer ID: {}", customer.getCustomerId());
//        }
//        Optional<AccountDetails> accountOptional = accountDetailsRepository.findByCustomer_CustomerId(customer.getCustomerId());
//        if (accountOptional.isPresent()) {
//            AccountDetails account = accountOptional.get();
//            account.setIsActive(false);
//            accountDetailsRepository.save(account);
//            logger.debug("Account deactivated for customer ID: {}", customer.getCustomerId());
//        }
//        customerRepository.save(customer);
//        logger.debug("Customer status updated to 'DEACTIVATED' for customer ID: {}", customer.getCustomerId());
//    }
//
//
//    @Transactional
//    public String acceptDeactivationRequest(String customerId) {
//        logger.info("Accepting reactivation request for customer ID: {}", customerId);
//        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
//        if (optionalCustomer.isEmpty()) {
//            logger.error("Customer not found with ID: {}", customerId);
//            throw new RuntimeException("Customer not found with ID: " + customerId);
//        }
//        Customer customer = optionalCustomer.get();
//        // Check if the customer has an account and ATM card
//        Optional<AccountDetails> accountOptional = accountDetailsRepository.findByCustomer_CustomerId(customerId);
//        Optional<ATMCard> atmCardOptional = atmCardRepository.findByCustomer_CustomerId(customerId);
//        if (accountOptional.isPresent() && atmCardOptional.isPresent()) {
//            logger.info("Customer has an account and ATM card. Updating status to 'CREATED'.");
//            customer.setAccountStatus(created);
//            AccountDetails account = accountOptional.get();
//            account.setIsActive(true);
//            accountDetailsRepository.save(account);
//            ATMCard atmCard = atmCardOptional.get();
//            atmCard.setIsActive(true);
//            atmCardRepository.save(atmCard);
//            sendEmail(customer, "Your account has been reactivated",
//                    "Dear " + customer.getFullName() + ",\n\nYour account has been reactivated along with your ATM card.\n\nBest regards,\nYour Bank Team");
//        } else {
//            // The customer does not have an account or ATM card, so update the status to 'NEED_TO_CREATE'
//            logger.info("Customer has no account or ATM card. Updating status to 'NEED_TO_CREATE'.");
//            customer.setAccountStatus(pendingStatus);
//            sendEmail(customer, "Account Creation Required",
//                    "Dear " + customer.getFullName() + ",\n\nYour account has been deactivated. To continue, please complete the account creation process.\n\nBest regards,\nYour Bank Team");
//        }
//        // Save the updated customer status
//        customerRepository.save(customer);
//        logger.info("Deactivation request accepted and status updated for customer ID: {}", customerId);
//        return "Deactivation request accepted. Customer status updated.";
//    }
//
//    private void sendEmail(Customer customer, String subject, String messageBody) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(customer.getEmail());
//        message.setSubject(subject);
//        message.setText(messageBody);
//        try {
//            javaMailSender.send(message);
//            logger.info("Email sent to customer: {}", customer.getEmail());
//        } catch (Exception e) {
//            logger.error("Error sending email to customer: {}", customer.getEmail(), e);
//        }
//    }
//
//    public boolean isValidEmail(String email) {
//        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
//        Pattern pattern = Pattern.compile(emailRegex);
//        return email != null && pattern.matcher(email).matches();
//    }
//
//
//}

package com.example.Bank_Management.ServiceImpl;

import com.example.Bank_Management.DTO.CustomerDTO;
import com.example.Bank_Management.DTO.RoleApprovalRequestDTO;
import com.example.Bank_Management.Entity.*;
import com.example.Bank_Management.Repository.*;
import com.example.Bank_Management.Service.CustomerService;
import com.example.Bank_Management.Service.EmailServices;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final RoleApprovalRequestRepository roleApprovalRequestRepository;
    private final RoleRepository roleRepository;
    private final EmailServices emailServices;
    private final AccountDetailsRepository accountDetailsRepository;
    private final PasswordEncoder passwordEncoder;
    private final ATMCardRepository atmCardRepository;
    private final JavaMailSender javaMailSender;
    private final Map<String, String> otpStorage = new HashMap<>();

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository,
                               RoleApprovalRequestRepository roleApprovalRequestRepository,
                               RoleRepository roleRepository,
                               EmailServices emailServices,
                               AccountDetailsRepository accountDetailsRepository,
                               PasswordEncoder passwordEncoder,
                               ATMCardRepository atmCardRepository,
                               JavaMailSender javaMailSender) {
        this.customerRepository = customerRepository;
        this.roleApprovalRequestRepository = roleApprovalRequestRepository;
        this.roleRepository = roleRepository;
        this.emailServices = emailServices;
        this.accountDetailsRepository = accountDetailsRepository;
        this.passwordEncoder = passwordEncoder;
        this.atmCardRepository = atmCardRepository;
        this.javaMailSender = javaMailSender;
        System.out.println("Onject created");
    }

    @Value("${customer.account.status.pending}")
    private String pendingStatus;
    @Value("${customer.account.status.approval}")
    private String approvalStatus;
    @Value("${customer.account.status.created}")
    private String created;
    @Value("${customer.account.status.deactivated}")
    private String deactivated;
    @Value("${bank.management.email}")
    private String bankEmail;
    @Value("${customer.account.status.reject}")
    private String reject;

    @Transactional
    public CustomerDTO registerCustomer(Customer customer, String roleName, String otp) {
        String email = customer.getEmail().trim();
        if (!isValidEmail(email)) {
            logger.error("Invalid email format in registration: {}", email);
            throw new IllegalArgumentException("Invalid email address format.");
        }
        logger.info("Registering customer: {}", email);
        if (!emailServices.validateOtp(email, otp)) {
            logger.warn("Invalid OTP entered for email: {}", email);
            throw new RuntimeException("Invalid OTP. Please try again.");
        }
        validatePan(customer);
        customer.setCustomerId(generateCustomerId());
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        Role defaultRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> {
                    logger.error("Default role CUSTOMER not found");
                    return new RuntimeException("Default role CUSTOMER not found");
                });
        customer.setRole(defaultRole);
        logger.info("Assigned default role ROLE_CUSTOMER to {}", email);
        emailServices.sendRegistrationSuccessEmail(email, customer.getCustomerId());
        Customer savedCustomer = customerRepository.save(customer);
        logger.info("Customer registered successfully: {}", savedCustomer.getCustomerId());
        return convertToCustomerDTO(savedCustomer);
    }

    @Transactional
    public String resetPassword(String email, String otp, String newPassword) {
        logger.info("Resetting password for email: {}", email);

        // Validate OTP using EmailServices
        if (!emailServices.validateOtp(email, otp)) {
            logger.warn("Invalid or expired OTP for email: {}", email);
            throw new RuntimeException("Invalid or expired OTP");
        }

        // Find customer by email
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.error("Customer not found with email: {}", email);
                    return new RuntimeException("Customer not found with email: " + email);
                });

        // Encode and update the password
        customer.setPassword(passwordEncoder.encode(newPassword));
        customerRepository.save(customer);
        logger.info("Password updated successfully for email: {}", email);

        // Send confirmation email
        emailServices.sendPasswordChangeConfirmationEmail(email);

        return "Password reset successful";
    }


    private CustomerDTO convertToCustomerDTO(Customer customer) {
        return new CustomerDTO(
                customer.getCustomerId(),
                customer.getFullName(),
                customer.getMobileNo(),
                customer.getEmail(),
                customer.getPanNo(),
                customer.getDob(),
                customer.getGender(),
                customer.getAddress(),
                customer.getUserName(),
                customer.getCreatedAt(),
                customer.getUpdatedAt(),
                customer.getRole().getName(),
                customer.getAccountStatus()
        );
    }

    @Transactional
    public void validatePan(Customer customer) {
        String pan = customer.getPanNo();
        String customerFirstLetter = customer.getFullName().substring(0, 1).toUpperCase();
        if (!pan.matches("^[A-Z]{4}" + customerFirstLetter + "[0-9]{4}[A-Z]$")) {
            throw new IllegalArgumentException("Invalid PAN format: The 5th character must match the first letter of the customer's name.");
        }
    }

    @Transactional
    public String sendOtp(String email) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        otpStorage.put(email, otp);
        emailServices.sendEmail(email, "OTP Verification", "Your OTP is: " + otp);
        return "OTP sent successfully";
    }

    @Transactional
    public String requestRoleUpdate(String email, String roleName) {
        logger.info("Role update requested for email: {} to role: {}", email, roleName);
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        if (customer.getRole().getName().equals(roleName)) {
            logger.warn("Customer {} already has the requested role: {}", email, roleName);
            return "You already have the requested role.";
        }
        Role requestedRole = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        RoleApprovalRequest request = new RoleApprovalRequest(customer, requestedRole, LocalDateTime.now(), LocalDateTime.now().plusHours(24));
        request.setStatus(pendingStatus);
        roleApprovalRequestRepository.save(request);
        emailServices.sendRoleUpdateRequestEmail(bankEmail, customer.getFullName(), customer.getEmail(), roleName);
        logger.info("Role update request submitted for email: {}", email);
        return "Role update request submitted. Awaiting approval.";
    }

    @Transactional
    public String approveRole(Long requestId) {
        logger.info("Approving role request ID: {}", requestId);
        RoleApprovalRequest request = roleApprovalRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        if (!pendingStatus.equals(request.getStatus())) {
            logger.warn("Request ID {} has already been processed.", requestId);
            return "Request has already been processed.";
        }
        Customer customer = request.getCustomer();
        customer.setRole(request.getRequestedRole());
        customerRepository.save(customer);
        request.setStatus(approvalStatus);
        roleApprovalRequestRepository.save(request);
        emailServices.sendRoleApprovalEmail(customer.getEmail(), customer.getFullName(), request.getRequestedRole().getName());
        logger.info("Role request ID {} approved successfully and email notification sent.", requestId);
        return "Role approved successfully!";
    }

    @Transactional
    public String rejectRole(Long requestId) {
        logger.info("Rejecting role request ID: {}", requestId);
        RoleApprovalRequest request = roleApprovalRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        if (!pendingStatus.equals(request.getStatus())) {
            logger.warn("Request ID {} has already been processed.", requestId);
            return "Request has already been processed.";
        }
        request.setStatus(reject);
        roleApprovalRequestRepository.save(request);
        Customer customer = request.getCustomer();
        emailServices.sendRoleRejectionEmail(customer.getEmail(), customer.getFullName(), request.getRequestedRole().getName());
        logger.info("Role request ID {} rejected successfully and email notification sent.", requestId);
        return "Role rejected successfully!";
    }

    @Transactional
    public String generateOtp() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    public String generateCustomerId() {
        return "CUS" + String.format("%05d", new Random().nextInt(100000));
    }

    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::convertToCustomerDTO)
                .collect(Collectors.toList());
    }

    public List<RoleApprovalRequestDTO> getAllRoleRequest() {
        List<RoleApprovalRequest> requests = roleApprovalRequestRepository.findByStatus(pendingStatus);
        return requests.stream()
                .map(req -> new RoleApprovalRequestDTO(
                        req.getId(),
                        req.getCustomer().getFullName(),
                        req.getCustomer().getEmail(),
                        req.getStatus(),
                        req.getRequestTime(),
                        req.getExpirationTime()
                ))
                .collect(Collectors.toList());
    }

    public CustomerDTO getCustomerById(String customerId) {
        logger.info("Retrieving customer details for customer ID: {}", customerId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
        return convertToCustomerDTO(customer);
    }

    public Customer getCustomerByUsername(String username) {
        return customerRepository.findByUserName(username)
                .orElseThrow(() -> new RuntimeException("Customer not found with username: " + username));
    }

    @Transactional
    public CustomerDTO updateCustomer(String customerId, Customer customerDetails) {
        logger.info("Updating customer details for customer ID: {}", customerId);
        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
        if (optionalCustomer.isPresent()) {
            Customer existingCustomer = optionalCustomer.get();
            if (customerDetails.getFullName() != null) {
                existingCustomer.setFullName(customerDetails.getFullName());
            }
            if (customerDetails.getMobileNo() != null) {
                existingCustomer.setMobileNo(customerDetails.getMobileNo());
            }
            if (customerDetails.getEmail() != null) {
                existingCustomer.setEmail(customerDetails.getEmail());
            }
            if (customerDetails.getPanNo() != null) {
                existingCustomer.setPanNo(customerDetails.getPanNo());
            }
            if (customerDetails.getDob() != null) {
                existingCustomer.setDob(customerDetails.getDob());
            }
            if (customerDetails.getGender() != null) {
                existingCustomer.setGender(customerDetails.getGender());
            }
            if (customerDetails.getAddress() != null) {
                existingCustomer.setAddress(customerDetails.getAddress());
            }
            if (customerDetails.getUserName() != null) {
                existingCustomer.setUserName(customerDetails.getUserName());
            }
            if (customerDetails.getPassword() != null && !customerDetails.getPassword().isEmpty()) {
                existingCustomer.setPassword(passwordEncoder.encode(customerDetails.getPassword()));
            }
            logger.info("Customer details updated successfully for customer ID: {}", customerId);
            customerRepository.save(existingCustomer);
            return convertToCustomerDTO(existingCustomer);
        } else {
            logger.error("Customer not found with ID: {}", customerId);
            throw new RuntimeException("Customer not found with ID: " + customerId);
        }
    }

    @Transactional
    public boolean deleteCustomer(String customerId) {
        logger.info("Attempting to delete customer with ID: {}", customerId);
        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
        if (optionalCustomer.isPresent()) {
            Customer customer = optionalCustomer.get();
            if (created.equals(customer.getAccountStatus()) && customer.getAtmCard() != null) {
                logger.info("Customer has an account and ATM card. Deactivating...");
                deactivateCustomer(customer);
                emailServices.sendEmail(customer);
                logger.info("Customer with ID: {} has been deactivated successfully.", customerId);
                return true;
            } else {
                logger.info("Customer has no associated account or ATM card. Deleting permanently...");
                emailServices.sendEmail(customer);
                customerRepository.delete(customer);
                logger.info("Customer with ID: {} has been permanently deleted.", customerId);
                return true;
            }
        } else {
            logger.warn("Customer with ID: {} not found.", customerId);
            throw new RuntimeException("Customer not found with ID: " + customerId);
        }
    }

    private void deactivateCustomer(Customer customer) {
        logger.debug("Deactivating customer, account, and ATM card for customer ID: {}", customer.getCustomerId());
        customer.setAccountStatus(deactivated);
        if (customer.getAtmCard() != null) {
            ATMCard atmCard = customer.getAtmCard();
            atmCard.setIsActive(false);
            atmCardRepository.save(atmCard);
        }
        Optional<AccountDetails> accountOptional = accountDetailsRepository.findByCustomer_CustomerId(customer.getCustomerId());
        accountOptional.ifPresent(account -> {
            account.setIsActive(false);
            accountDetailsRepository.save(account);
        });
        customerRepository.save(customer);
    }

    @Transactional
    public String acceptDeactivationRequest(String customerId) {
        logger.info("Accepting reactivation request for customer ID: {}", customerId);
        Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
        if (optionalCustomer.isEmpty()) {
            logger.error("Customer not found with ID: {}", customerId);
            throw new RuntimeException("Customer not found with ID: " + customerId);
        }
        Customer customer = optionalCustomer.get();
        Optional<AccountDetails> accountOptional = accountDetailsRepository.findByCustomer_CustomerId(customerId);
        Optional<ATMCard> atmCardOptional = atmCardRepository.findByCustomer_CustomerId(customerId);
        if (accountOptional.isPresent() && atmCardOptional.isPresent()) {
            customer.setAccountStatus(created);
            accountOptional.get().setIsActive(true);
            accountDetailsRepository.save(accountOptional.get());
            atmCardOptional.get().setIsActive(true);
            atmCardRepository.save(atmCardOptional.get());
            sendEmail(customer, "Your account has been reactivated", "Dear " + customer.getFullName() + ",\n\nYour account has been reactivated along with your ATM card.\n\nBest regards,\nYour Bank Team");
        } else {
            customer.setAccountStatus(pendingStatus);
            sendEmail(customer, "Account Creation Required", "Dear " + customer.getFullName() + ",\n\nYour account has been deactivated. To continue, please complete the account creation process.\n\nBest regards,\nYour Bank Team");
        }
        customerRepository.save(customer);
        return "Deactivation request accepted. Customer status updated.";
    }

    private void sendEmail(Customer customer, String subject, String messageBody) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(customer.getEmail());
        message.setSubject(subject);
        message.setText(messageBody);
        try {
            javaMailSender.send(message);
            logger.info("Email sent to customer: {}", customer.getEmail());
        } catch (Exception e) {
            logger.error("Error sending email to customer: {}", customer.getEmail(), e);
        }
    }

    public boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && Pattern.compile(emailRegex).matcher(email).matches();
    }
}
