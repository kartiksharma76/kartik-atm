package com.kartik.atm.util;

import java.util.Random;

/**
 * Utility for generating unique ATM-style identifiers.
 */
public class AccountNumberGenerator {

    private static final String PREFIX = "KATM";
    private static final Random RANDOM = new Random();

    private AccountNumberGenerator() {}

    /**
     * Generates a candidate account number in the format {@code KATM<10-digit-number>}.
     * Callers are responsible for checking uniqueness against the database.
     */
    public static String generate() {
        long number = 1_000_000_000L + (long) (RANDOM.nextDouble() * 9_000_000_000L);
        return PREFIX + number;
    }

    /**
     * Formats a 16-digit numeric string as a card number (groups of 4, separated by dashes).
     * Pads with leading zeros if shorter than 16 digits.
     */
    public static String formatCardNumber(String digits) {
        digits = digits.replaceAll("\\D", "");
        if (digits.length() < 16) {
            digits = String.format("%-16s", digits).replace(' ', '0');
        }
        digits = digits.substring(0, 16);
        return digits.substring(0, 4) + "-"
             + digits.substring(4, 8) + "-"
             + digits.substring(8, 12) + "-"
             + digits.substring(12, 16);
    }

    /**
     * Generates a 16-digit Visa-style card number starting with "4".
     */
    public static String generateCardNumber() {
        long suffix = Math.abs(RANDOM.nextLong()) % 1_000_000_000_000_000L;
        return formatCardNumber("4" + String.format("%015d", suffix));
    }

    /**
     * Generates a unique transaction ID in the format {@code TXN<timestamp><4-random-digits>}.
     */
    public static String generateTransactionId() {
        int rand = 1000 + RANDOM.nextInt(9000);
        return "TXN" + System.currentTimeMillis() + rand;
    }

    /**
     * Generates a ticket number in the format {@code TKT<timestamp>}.
     */
    public static String generateTicketNumber() {
        return "TKT" + System.currentTimeMillis();
    }

    /**
     * Generates a loan number in the format {@code LN<timestamp>}.
     */
    public static String generateLoanNumber() {
        return "LN" + System.currentTimeMillis();
    }
}
