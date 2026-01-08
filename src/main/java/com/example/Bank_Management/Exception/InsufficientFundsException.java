package com.example.Bank_Management.Exception;

public class InsufficientFundsException extends Exception{
        public InsufficientFundsException(String message) {
            super(message);
        }
}