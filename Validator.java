package service;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeParseException;

/** Input rules. A broken rule throws IllegalArgumentException with a message for the user. */
public final class Validator {
    private Validator() { }

    public static String text(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(field + " cannot contain | or line breaks.");
        }
        return value.trim();
    }

    public static String phone(String value) {
        String phone = text(value, "Phone");
        if (!phone.matches("\\+?\\d{7,15}")) throw new IllegalArgumentException("Phone must be 7 to 15 digits.");
        return phone;
    }

    public static LocalDate date(String value) {
        try {
            return LocalDate.parse(text(value, "Date"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must be real and written as YYYY-MM-DD.");
        }
    }

    public static LocalTime time(String value) {
        try {
            return LocalTime.parse(text(value, "Time"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Time must be written as HH:MM, for example 09:30.");
        }
    }

    public static BigDecimal money(String value) {
        try {
            BigDecimal amount = new BigDecimal(text(value, "Amount"));
            if (amount.signum() <= 0 || amount.scale() > 2 || amount.compareTo(new BigDecimal("1000000000")) > 0) {
                throw new IllegalArgumentException("Amount must be above 0, at most 1 billion, with up to 2 decimals.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Amount must be a number.");
        }
    }
}
