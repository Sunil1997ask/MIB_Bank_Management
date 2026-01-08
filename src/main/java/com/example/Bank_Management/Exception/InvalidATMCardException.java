package com.example.Bank_Management.Exception;

public class InvalidATMCardException extends RuntimeException {
    public InvalidATMCardException(String message) {
        super(message);
    }
}
