package com.example.Bank_Management.Configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtRequestFilter jwtFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS,"/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/customers/register",
                                "/customers/send-otp",
                                "/api/auth/login",
                                "/customers/role-requests/pending",
                                "/transactions/send-otp",
                                "/transactions/send-otp/atm",
                                "/transactions/deposit",
                                "/transactions/transfer",
                                "/transactions/customer/{customerId}",
                                "/customers/reset-password",
                                "/customers/forgot-password/send-otp"
                        ).permitAll()

                        // CUSTOMER_ROLE_ACCESS
                        .requestMatchers("/transactions/**",
                                "/api/auth/test-auth",
                                "/ministatement/request/{customerId}",
                                "/customers/getOwnCustomer/{customerId}",
                                "/check-pin-status/{cardNumber}",
                                "/change-pin",
                                "/customers/request-role-update",
                                "/transactions/withdraw-atm"
                        ).hasAuthority("ROLE_CUSTOMER")

                        // BANK_MANAGER_ROLE_ACCESS
                        .requestMatchers("/ministatement/approve/{requestId}",
                                "/customers/getAllCustomer",
                                "/customers/reject-role/{requestId}",
                                "/accounts/activateAccByCustId/**",
                                "/activate/{cardNumber}",
                                "/reactivate/{customerId}",
                                "/customers/approve-role/{requestId}"
                        ).hasAuthority("ROLE_BANK_MANAGER")

                        // BANK_STAFF, BANK_MANAGER
                        .requestMatchers("/accounts/createAccount",
                                "/accounts/createAccountWithCustomerId/{customerId}",
                                "/accounts/getAllAccount"
                        ).hasAnyAuthority("ROLE_BANK_STAFF", "ROLE_BANK_MANAGER")


                        //BANK_STAFF
                        .requestMatchers("/accounts/deactivateAccByCustId/**"
                        ).hasAuthority("ROLE_BANK_STAFF")

                        // ANY ROLE CAN ACCESS
                        .requestMatchers("/accounts/**",
                                "/customers/getCustomer/{customerId}",
                                "/customers/update/{customerId}",
                                "/accounts/getAccountByAccountNo/{accountNo}",
                                "/accounts/getFullCustomerDetails/{customerId}",
                                "/transactions/**"
                        ).hasAnyAuthority("ROLE_BANK_STAFF", "ROLE_BANK_MANAGER", "ROLE_CUSTOMER")
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

//data retendency - for table management for staff and customer management