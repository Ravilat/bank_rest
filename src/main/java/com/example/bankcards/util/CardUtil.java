package com.example.bankcards.util;

import java.security.SecureRandom;

public final class CardUtil {

    private CardUtil() {
    }

    public static String generateCardNumber() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    public static String getMaskNumber(String number) {
        if (number.length() != 16) {
            throw new IllegalArgumentException("Invalid card number length");
        }
        return "*".repeat(12) + number.substring(12);
    }

}
