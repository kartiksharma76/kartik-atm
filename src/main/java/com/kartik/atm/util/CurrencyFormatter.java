package com.kartik.atm.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility for formatting currency values in the Indian Rupee (INR) locale.
 */
public class CurrencyFormatter {

    private static final Locale INDIA = new Locale("en", "IN");
    private static final NumberFormat INR_FORMAT = NumberFormat.getCurrencyInstance(INDIA);

    private CurrencyFormatter() {}

    /**
     * Formats a {@link BigDecimal} as an INR currency string, e.g. {@code ₹1,00,000.00}.
     */
    public static String format(BigDecimal amount) {
        if (amount == null) return "₹0.00";
        return INR_FORMAT.format(amount.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Formats a {@code double} as an INR currency string.
     */
    public static String format(double amount) {
        return format(BigDecimal.valueOf(amount));
    }

    /**
     * Returns a plain numeric string rounded to 2 decimal places, no currency symbol.
     */
    public static String plain(BigDecimal amount) {
        if (amount == null) return "0.00";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Abbreviates large amounts: ₹1.5L, ₹2.3Cr, etc.
     */
    public static String abbreviate(BigDecimal amount) {
        if (amount == null) return "₹0";
        double val = amount.doubleValue();
        if (val >= 1_00_00_000) return String.format("₹%.1fCr", val / 1_00_00_000);
        if (val >= 1_00_000)    return String.format("₹%.1fL",  val / 1_00_000);
        if (val >= 1_000)       return String.format("₹%.1fK",  val / 1_000);
        return "₹" + plain(amount);
    }
}
