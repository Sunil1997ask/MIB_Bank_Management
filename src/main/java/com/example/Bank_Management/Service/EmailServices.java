package com.example.Bank_Management.Service;

import com.example.Bank_Management.Entity.*;
import com.example.Bank_Management.Repository.CustomerRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class EmailServices {

    private static final Logger logger = LoggerFactory.getLogger(EmailServices.class);
    @Value("${bank.management.email}")
    private String bankEmail;
    @Value("${customer.account.status.deactivated}")
    private String deactivated;

    private final CustomerRepository customerRepository;
    private final JavaMailSender javaMailSender;

    @Autowired
    public EmailServices(JavaMailSender javaMailSender,CustomerRepository customerRepository) {
        this.javaMailSender = javaMailSender;
        this.customerRepository = customerRepository;
    }

    private final Map<String, String> otpStore = new HashMap<>();
    private final Map<String, Long> otpTimestampStore = new HashMap<>();
    private static final long OTP_EXPIRY_TIME = 5 * 60 * 1000; // 5 minutes

    public String sendOtp(String toEmail) {
        logger.info("Checking existing OTP for email: {}", toEmail);
        long currentTime = System.currentTimeMillis();
        if (otpStore.containsKey(toEmail) && otpTimestampStore.containsKey(toEmail)) {
            long otpTime = otpTimestampStore.get(toEmail);
            if (currentTime - otpTime < OTP_EXPIRY_TIME) {
                logger.warn("Existing OTP is still valid for email: {}", toEmail);
                return "An OTP has already been sent. Please check your email or wait for 5 minutes.";
            }
        }
        try {
            String otp = generateOtp();
            logger.info("New OTP generated for {}: {}", toEmail, otp);
            otpStore.put(toEmail, otp);
            otpTimestampStore.put(toEmail, currentTime);
            logger.info("OTP stored for {}:{} (expires in 5 mins)", toEmail, otp);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("OTP Confirmation");
            message.setText("Your OTP is: " + otp + "\n\nThis OTP is valid for 5 minutes.");
            javaMailSender.send(message);
            logger.info("OTP email successfully sent to: {}", toEmail);
            return "OTP has been sent to your email successfully.";
        } catch (Exception e) {
            logger.error("Failed to send OTP email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send OTP email. Please try again later.");
        }
    }

    public boolean validateOtp(String toEmail, String enteredOtp) {
        logger.info("Validating OTP for email: {}", toEmail);
        if (!otpStore.containsKey(toEmail)) {
            logger.warn("No OTP found for email: {}", toEmail);
            return false; // No OTP exists
        }
        long currentTime = System.currentTimeMillis();
        long otpTime = otpTimestampStore.getOrDefault(toEmail, 0L);
        if (currentTime - otpTime > OTP_EXPIRY_TIME) {
            logger.warn("OTP expired for email: {}", toEmail);
            otpStore.remove(toEmail); // Remove expired OTP
            otpTimestampStore.remove(toEmail);
            return false;
        }
        if (otpStore.get(toEmail).equals(enteredOtp)) {
            logger.info("OTP successfully validated for email: {}", toEmail);
            otpStore.remove(toEmail); // Remove after successful validation
            otpTimestampStore.remove(toEmail);
            return true;
        } else {
            logger.warn("Invalid OTP entered for email: {}", toEmail);
            return false;
        }
    }

//  Clears the stored OTP for a given email.
    public void clearOtp(String email) {
        otpStore.remove(email);
        otpTimestampStore.remove(email);
        logger.info("OTP cleared for email: {}", email);
    }

//    Generates a 6-digit OTP.
    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

//    Sends a general email.
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(bankEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            javaMailSender.send(message);
            logger.info("Email sent to {} with subject: {}", to, subject);
        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send email. Please try again later.");
        }
    }

    // Method for Unauthorized Access Attempt Email
    public void sendUnauthorizedAccessAlert(String customerEmail, String attackerName) {
        String subject = "Unauthorized Access Attempt Detected!";
        String body = "Dear " + attackerName + ",\n\n" +
                "We detected an unauthorized attempt to access another customer's details.\n" +
                "This action is not permitted. If this wasn't you, please contact our support team immediately.\n\n" +
                "Regards,\nMIB Bank Management Team";
        sendEmail(customerEmail, subject, body);
    }

    // Method for Unauthorized Update Attempt Email
    public void sendUnauthorizedUpdateAlert(String customerEmail, String attackerName) {
        String subject = "Unauthorized Update Attempt Detected!";
        String body = "Dear " + attackerName + ",\n\n" +
                "We detected an unauthorized attempt to update another customer's details.\n" +
                "This action is not permitted. If this wasn't you, please contact our support team immediately.\n\n" +
                "Regards,\nBank Management Team";
        sendEmail(customerEmail, subject, body);
    }

    // Method for Target Customer Alert
    public void sendTargetCustomerAlert(String targetEmail, String targetName, String action) {
        String subject = "Security Alert: Unauthorized Action Detected";
        String body = "Dear " + targetName + ",\n\n" +
                "Someone attempted to " + action + " your account details. If this wasn't you, " +
                "please review your account security immediately and report any suspicious activity.\n\n" +
                "Regards,\nMIB Bank Management Team";
        sendEmail(targetEmail, subject, body);
    }

    // Send Account Creation Email
    public void sendAccountCreationEmail(Customer customer, AccountDetails account, ATMCard atmCard) {
        String subject = "Bank Account & ATM Card Created Successfully!";
        String maskedCardNumber = maskCardNumber(atmCard.getCardNumber());
        String message = String.format(
                "Dear %s,\n\nYour bank account has been created successfully.\n" +
                        "Account No: %s\nMinimum Balance: ₹5000\n\n" +
                        "Your ATM Card Details:\nCard Number: %s\nExpiry Date: %s\n\n" +
                        "Thank you for banking with us!",
                customer.getFullName(), account.getAccountNo(),
                maskedCardNumber, atmCard.getExpiryDate()
        );
        sendEmail(customer.getEmail(), subject, message);
    }

    // Helper method to mask card number
    private String maskCardNumber(String cardNumber) {
        if (cardNumber != null && cardNumber.length() == 16) {
            return cardNumber.substring(0, 4) + " **** **** " + cardNumber.substring(12);
        }
        return "Invalid Card Number";
    }

    @Transactional
    public void sendRegistrationSuccessEmail(String email, String customerId) {
        String subject = "Welcome to Our Bank!";
        String message = "Dear Customer,\n\n" +
                "Your registration was successful! Your Customer ID is: " + customerId + "\n\n" +
                "Thank you for joining us!\n\n" +
                "Best Regards,\nYour Bank Team";
        sendEmail(email, subject, message);
    }

    public void sendEmailToBank(Customer customer) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(bankEmail);
        helper.setSubject("Mini Statement Request - Approval Needed");
        helper.setText("Dear Bank Manager,\n\n"
                + "Customer " + customer.getFullName() + " (ID: " + customer.getCustomerId() + ") has requested a mini statement.\n"
                + "Please review and approve the request.\n\n"
                + "Best regards,\nBank System");
        javaMailSender.send(message);
    }

    public void sendEmailWithAttachment(String recipientEmail, byte[] pdfBytes) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(recipientEmail);
        helper.setSubject("Your Mini Statement");
        helper.setText("Dear Customer,\n\nPlease find your mini statement attached.\n\nBest regards,\nMIB Bank");
        helper.addAttachment("MiniStatement.pdf", () -> new java.io.ByteArrayInputStream(pdfBytes));
        javaMailSender.send(message);
    }

    //  Sends an email notification after a transaction.
    public void sendTransactionEmail(AccountDetails account, String subject, BigDecimal amount, TransactionMode transactionMode, TransactionType transactionType) {
        if (account.getCustomer() == null || account.getCustomer().getEmail() == null) {
            logger.warn("Email not sent. Customer email not available for account: {}", account.getAccountNo());
            return;
        }
        String email = account.getCustomer().getEmail();
        String message = "Dear " + account.getCustomer().getFullName() + ",\n\n"
                + "Your bank account (" + account.getAccountNo() + ") has undergone a " + transactionType + ".\n"
                + "Amount: " + amount + "\n"
                + "Transaction Mode: " + transactionMode + "\n"
                + "Date: " + LocalDateTime.now() + "\n\n"
                + "If this wasn't you, please contact customer support immediately.\n\n"
                + "Thank you,\nMIB Bank";
        sendEmail(email, subject, message);
    }

    public void sendMinimumBalanceAlert(AccountDetails account) {
        if (account.getCustomer() == null || account.getCustomer().getEmail() == null) {
            logger.warn("Minimum balance alert email not sent. Customer email not available for account: {}", account.getAccountNo());
            return;
        }
        String email = account.getCustomer().getEmail();
        String subject = "Alert: Minimum Balance Requirement Not Met";
        String message = "Dear " + account.getCustomer().getFullName() + ",\n\n"
                + "Your recent transaction was declined as it would cause your balance to fall below the minimum required amount of ₹5000.\n"
                + "Please maintain a sufficient balance to ensure smooth transactions.\n\n"
                + "Thank you,\nMIB Bank";
        sendEmail(email, subject, message);
        logger.info("Minimum balance alert sent to {}", email);
    }

    public void sendChangePinEmail(String recipientEmail, String customerName, String cardNumber) {
        if (recipientEmail == null) {
            return;
        }
        String subject = "Urgent: Change Your Default ATM PIN";
        String message = "Dear " + customerName + ",\n\n"
                + "For security reasons, you must change your ATM PIN before using your card for transactions.\n"
                + "Your transaction attempt was blocked because your ATM PIN is still set to the default value.\n\n"
                + "Please log in to your account and update your ATM PIN immediately.\n\n"
                + "Thank you,\nMIB Bank";
        try {
            MimeMessage emailMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(emailMessage, true);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(message);
            javaMailSender.send(emailMessage);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendCardBlockedEmail(String recipientEmail, String customerName, String cardNumber) {
        if (recipientEmail == null) {
            return;
        }
        String subject = "Alert: Your ATM Card Has Been Blocked!";
        String message = "Dear " + customerName + ",\n\n"
                + "Your ATM card (" + cardNumber + ") has been temporarily blocked due to multiple incorrect PIN attempts.\n"
                + "For security reasons, you need to contact the bank to reactivate your card.\n\n"
                + "Thank you,\nMIB Bank";
        try {
            MimeMessage emailMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(emailMessage, true);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(message);
            javaMailSender.send(emailMessage);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendRoleUpdateRequestEmail(String managerEmail, String customerName, String customerEmail, String roleName) {
        if (managerEmail == null) {
            return;
        }
        String subject = "New Role Approval Request";
        String message = "Customer " + customerName + " (Email: " + customerEmail + ") has requested the role: " + roleName + ".\n\n"
                + "Please review and approve the request.\n\n"
                + "Thank you,\nMIB Bank";
        try {
            MimeMessage emailMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(emailMessage, true);
            helper.setTo(managerEmail);
            helper.setSubject(subject);
            helper.setText(message);
            javaMailSender.send(emailMessage);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendRoleApprovalEmail(String recipientEmail, String customerName, String roleName) {
        if (recipientEmail == null) {
            return;
        }
        String subject = "Role Approval Notification";
        String message = "Dear " + customerName + ",\n\n"
                + "Your request for the role '" + roleName + "' has been approved.\n\n"
                + "You can now log in with your new role privileges.\n\n"
                + "Best regards,\nMIB Bank Team";
        try {
            MimeMessage emailMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(emailMessage, true);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(message);
            javaMailSender.send(emailMessage);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendRoleRejectionEmail(String recipientEmail, String customerName, String roleName) {
        if (recipientEmail == null) {
            return;
        }
        String subject = "Role Rejection Notification";
        String message = "Dear " + customerName + ",\n\n"
                + "Unfortunately, your request for the role '" + roleName + "' has been rejected.\n\n"
                + "If you have any questions, please contact the bank.\n\n"
                + "Best regards,\nMIB Bank Team";
        try {
            MimeMessage emailMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(emailMessage, true);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(message);
            javaMailSender.send(emailMessage);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendAccountDeactivationEmail(Customer customer) {
        String subject = "Important: Your Bank Account Has Been Deactivated";
        String body ="Dear " + customer.getFullName() + ",\n\n"
                + "We regret to inform you that your bank account has been deactivated."+",\n\n"
                + "If this was a mistake, please contact our support team immediately."+",\n\n"
                + "Customer ID:  " + customer.getCustomerId() + ",\n\n"
                + "Regards,"+",\n\n"
                + "MIB Bank Team";
        sendEmail(customer.getEmail(), subject, body);
    }

    public void sendAccountActivationEmail(Customer customer) {
        String subject = " \uD83C\uDF89 Congratulations! Your Bank Account is Now Activated";

        String body = "Dear " + customer.getFullName() + ",\n\n"
                + "We are pleased to inform you that your bank account has been successfully activated.\n"
                + "You can now access all banking services, including online banking, fund transfers, and ATM withdrawals.\n\n"
                + "Customer ID: " + customer.getCustomerId() + "\n\n"
                + "If you have any questions, feel free to contact our support team.\n\n"
                + "Regards,\n"
                + "MIB Bank Team";

        sendEmail(customer.getEmail(), subject, body);
    }

    public void sendEmail(Customer customer) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(customer.getEmail());
        message.setSubject("Account Status Notification");
        String emailBody;
        if (deactivated.equals(customer.getAccountStatus())) {
            emailBody = "Dear " + customer.getFullName() + ",\n\nYour account has been deactivated.\n\nThank you.";
        } else {
            emailBody = "Dear " + customer.getFullName() + ",\n\nYour account has been permanently deleted.\n\nThank you.";
        }
        message.setText(emailBody);
        try {
            javaMailSender.send(message);
            logger.info("Email sent to customer: {}", customer.getEmail());
        } catch (Exception e) {
            logger.error("Error sending email to customer: {}", customer.getEmail(), e);
        }
    }

    public void sendResetPasswordOtpEmail(String email, String otp) {
        String subject = "Reset Your Password - OTP Inside";
        String message = "Dear Customer,\n\n" +
                "You have requested to reset your password. Use the following OTP to proceed:\n\n" +
                "OTP: " + otp + "\n\n" +
                "This OTP is valid for 5 minutes. Do not share it with anyone.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "Regards,\nMIB Bank Team";
        sendEmail(email, subject, message);
    }

    public void sendPasswordChangeConfirmationEmail(String email) {
        String subject = "Your Password Has Been Successfully Changed";
        String message = "Dear Customer,\n\n" +
                "We want to let you know that your password was changed successfully.\n\n" +
                "If you did not perform this action, please contact our support team immediately.\n\n" +
                "Regards,\nMIB Bank Team";
        sendEmail(email, subject, message);
    }

}