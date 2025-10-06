package com.example.bankcards.exception;

public class CardNotFoundException extends RuntimeException {
    public CardNotFoundException(Long message) {
        super(String.valueOf(message));
    }
}
