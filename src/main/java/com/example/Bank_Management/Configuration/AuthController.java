//package com.example.Bank_Management.Configuration;
//
//import com.example.Bank_Management.Entity.AuthRequest;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.*;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//    @Autowired
//    private AuthenticationManager authenticationManager;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private UserDetailsService userDetailsService;
//
//    @PostMapping("/login")
//    public String login(@RequestBody AuthRequest authRequest) {
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(authRequest.getUserName(), authRequest.getPassword())
//        );
//        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUserName());
//        String role = userDetails.getAuthorities().stream()
//                .findFirst()
//                .map(GrantedAuthority::getAuthority)  // Extract the role name
//                .orElse(null);
//        if (role == null) {
//            throw new RuntimeException("User has no assigned role!");
//        }
//        return jwtUtil.generateToken(userDetails.getUsername(), role);
//    }
//
//    @GetMapping("/test-auth")
//    public ResponseEntity<?> testAuthentication(Authentication authentication) {
//        return ResponseEntity.ok(authentication);
//    }
//
//}

package com.example.Bank_Management.Configuration;

import com.example.Bank_Management.DTO.LoginResponseDTO;
import com.example.Bank_Management.Entity.AuthRequest;
import com.example.Bank_Management.Entity.Customer;
import com.example.Bank_Management.Repository.CustomerRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private CustomerRepository customerRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUserName(), authRequest.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUserName());
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse(null);

        if (role == null) {
            throw new RuntimeException("User has no assigned role!");
        }

        String token = jwtUtil.generateToken(userDetails.getUsername(), role);

        // 👇 Fetch full name from DB
        Optional<Customer> customer = customerRepository.findByUserName(authRequest.getUserName());

        if (customer == null) {
            return ResponseEntity.status(404).body("Customer not found.");
        }

        return ResponseEntity.ok(new LoginResponseDTO(token, customer.get().getFullName(),customer.get().getCustomerId()));
    }

    @GetMapping("/test-auth")
    public ResponseEntity<?> testAuthentication(Authentication authentication) {
        return ResponseEntity.ok(authentication);
    }
}
