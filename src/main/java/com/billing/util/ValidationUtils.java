package com.billing.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ValidationUtils {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("10000000");

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    public static String emptyToNull(String text) {
        if (isBlank(text)) {
            return null;
        }
        return text.trim();
    }

    public static BigDecimal parseAmount(String text, String fieldName) throws ValidationException {
        if (isBlank(text)) {
            return null;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a number.");
        }

        if (amount.scale() > 2) {
            throw new ValidationException(fieldName + " can have at most 2 decimal places.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ValidationException(fieldName + " is too large.");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static int parseWholeNumber(String text, String fieldName) throws ValidationException {
        if (isBlank(text)) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
    }

    public static boolean isValidEmail(String email) {
        return email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }

    public static boolean isValidPhone(String phone) {
        return phone.matches("[0-9+\\- ]{7,15}");
    }
}
