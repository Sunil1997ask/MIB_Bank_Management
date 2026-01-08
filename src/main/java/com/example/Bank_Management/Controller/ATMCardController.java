package com.example.Bank_Management.Controller;

import com.example.Bank_Management.Service.ATMCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/atm")
public class ATMCardController {

    @Autowired
    private ATMCardService atmCardService;

    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @PostMapping("/change-pin")
    public String changeATMPin(@RequestParam String cardNumber, @RequestParam String oldPin, @RequestParam String newPin) {
        return atmCardService.changeATMPin(cardNumber, oldPin, newPin);
    }

    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @GetMapping("/check-pin-status/{cardNumber}")
    public boolean isPinChanged(@PathVariable String cardNumber) {
        return atmCardService.isPinChanged(cardNumber);
    }

    @PreAuthorize("hasRole('ROLE_BANK_MANAGER')")
    @PostMapping("/activate/{cardNumber}")
    public ResponseEntity<String> activateATMCard(@PathVariable String cardNumber) {
        String response = atmCardService.activateATMCard(cardNumber);
        return ResponseEntity.ok(response);
    }
}
