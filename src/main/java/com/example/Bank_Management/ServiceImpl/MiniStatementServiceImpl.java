package com.example.Bank_Management.ServiceImpl;

import com.example.Bank_Management.Entity.*;
import com.example.Bank_Management.Repository.*;
import com.example.Bank_Management.Service.EmailServices;
import com.example.Bank_Management.Service.MiniStatementService;
import com.itextpdf.kernel.pdf.EncryptionConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.UnitValue;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

@Service
public class MiniStatementServiceImpl implements MiniStatementService {
    private final MiniStatementRequestRepository miniStatementRequestRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final JavaMailSender mailSender;
    private final EmailServices emailServices;

    @Autowired
    public MiniStatementServiceImpl(MiniStatementRequestRepository miniStatementRequestRepository,
                                    CustomerRepository customerRepository,
                                    TransactionRepository transactionRepository,
                                    JavaMailSender mailSender,
                                    EmailServices emailServices){
        this.miniStatementRequestRepository = miniStatementRequestRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.mailSender = mailSender;
        this.emailServices = emailServices;
    }

    @Value("${bank.management.email}")
    private String bankEmail;


    // Customer requests mini statement
    public String requestMiniStatement(String customerId) throws MessagingException {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return "Customer not found!";
        }
        Customer customer = customerOpt.get();
        MiniStatementRequest request = new MiniStatementRequest();
        request.setCustomer(customer);
        request.setApproved(false);
        miniStatementRequestRepository.save(request);
        emailServices.sendEmailToBank(customer);
        return "Mini statement request sent for approval.";
    }

    // Bank manager approves request and sends mini statement
    public String approveAndSendMiniStatement(Long requestId) throws IOException, MessagingException {
        Optional<MiniStatementRequest> requestOpt = miniStatementRequestRepository.findById(requestId);
        if (requestOpt.isEmpty()) {
            return "Request not found!";
        }
        MiniStatementRequest request = requestOpt.get();
        request.setApproved(true);
        miniStatementRequestRepository.save(request);
        byte[] pdfBytes = generateMiniStatementPdf(request.getCustomer());
        emailServices.sendEmailWithAttachment(request.getCustomer().getEmail(), pdfBytes);
        return "Mini statement sent successfully!";
    }

    //Generating MiniStatement
    public byte[] generateMiniStatementPdf(Customer customer) {
        try {
            Pageable pageable = PageRequest.of(0, 5);
            List<Transaction> transactions = transactionRepository
                    .findByFromAccount_CustomerOrToAccount_CustomerOrderByTransactionDateDesc(customer, customer, pageable);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream,new WriterProperties()
                .setStandardEncryption(
                        customer.getCustomerId().getBytes(),
                        null,
                        EncryptionConstants.ALLOW_PRINTING,
                        EncryptionConstants.ENCRYPTION_AES_128
                ));
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);
            document.add(new Paragraph("Mini Statement").setTextAlignment(TextAlignment.CENTER).setBold());
            document.add(new Paragraph("Customer ID: " + customer.getCustomerId()));
            document.add(new Paragraph("Name: " + customer.getFullName()));
            document.add(new Paragraph("\n"));
            float[] columnWidths = {120f, 80f, 120f, 80f, 100f};
            Table table = new Table(UnitValue.createPercentArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));
            String[] headers = {"Date", "Type", "Transaction ID", "Amount", "Balance"};
            for (String header : headers) {
                table.addHeaderCell(new Cell().add(new Paragraph(header)).setBold());
            }
            for (Transaction tx : transactions) {
                table.addCell(new Paragraph(tx.getTransactionDate().toString()));
                table.addCell(new Paragraph(tx.getTransactionType().toString()));
                table.addCell(new Paragraph(tx.getTransactionId().toString()));
                table.addCell(new Paragraph(tx.getAmount().toString()));
                table.addCell(new Paragraph(tx.getBalanceAfterTransaction().toString()));
            }
            document.add(table);
            document.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            System.err.println("Error generating PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Get Latest Transactions
    public List<Transaction> getLatestTransactions(Customer customer) {
        Pageable pageable = PageRequest.of(0, 5);
        return transactionRepository.findByFromAccount_CustomerOrToAccount_CustomerOrderByTransactionDateDesc(customer, customer, pageable);
    }



}