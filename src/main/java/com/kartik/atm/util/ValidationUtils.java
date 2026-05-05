package com.kartik.atm.util;

import java.math.BigDecimal;

/**
 * Utility for common field-level validation checks used across services and controllers.
 */
public class ValidationUtils {

    private ValidationUtils() {}

    // ─── Patterns ────────────────────────────────────────────────────────────

    private static final String PAN_PATTERN      = "^[A-Z]{5}[0-9]{4}[A-Z]$";
    private static final String AADHAAR_PATTERN   = "^[0-9]{12}$";
    private static final String PHONE_PATTERN     = "^[0-9]{10}$";
    private static final String IFSC_PATTERN      = "^[A-Z]{4}0[A-Z0-9]{6}$";
    private static final String PIN_PATTERN       = "^[0-9]{4}$";
    private static final String EMAIL_PATTERN     = "^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$";

    // ─── Validators ──────────────────────────────────────────────────────────

    public static boolean isValidPan(String pan) {
        return pan != null && pan.matches(PAN_PATTERN);
    }

    public static boolean isValidAadhaar(String aadhaar) {
        return aadhaar != null && aadhaar.matches(AADHAAR_PATTERN);
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches(PHONE_PATTERN);
    }

    public static boolean isValidIfsc(String ifsc) {
        return ifsc != null && ifsc.matches(IFSC_PATTERN);
    }

    public static boolean isValidAtmPin(String pin) {
        return pin != null && pin.matches(PIN_PATTERN);
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches(EMAIL_PATTERN);
    }

    /**
     * Returns true if {@code amount} is positive and does not exceed {@code max}.
     */
    public static boolean isValidAmount(BigDecimal amount, BigDecimal max) {
        if (amount == null) return false;
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        if (max != null && amount.compareTo(max) > 0) return false;
        return true;
    }

    /**
     * Returns true if {@code amount} is greater than or equal to {@code min}.
     */
    public static boolean isAtLeast(BigDecimal amount, BigDecimal min) {
        return amount != null && min != null && amount.compareTo(min) >= 0;
    }

    /**
     * Returns true if both passwords are non-null and equal.
     */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    /**
     * Returns true if {@code value} is non-null and not blank after trimming.
     */
    public static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
