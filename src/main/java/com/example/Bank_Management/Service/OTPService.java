package com.example.Bank_Management.Service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OTPService {

    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    private final Random random = new Random();

//    public String generateOTP(String email) {
//        String otp = String.format("%06d", random.nextInt(1000000)); // Generates a 6-digit OTP
//        otpStorage.put(email, otp);
//        return otp;
//    }

//    public boolean validateOTP(String email, String otp) {
//        return otp.equals(otpStorage.get(email));
//    }

//    public void clearOTP(String email) {
//        otpStorage.remove(email);
//    }
}
