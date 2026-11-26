package com.saucedemo.utils;

import java.math.BigDecimal;
import java.util.List;

/**
 * Converts price texts such as "$29.99" or "Item total: $39.98" into BigDecimal.
 * BigDecimal, not double, because 0.1 + 0.2 is not exactly 0.3 in double.
 */
public final class Money {

    private Money() {
    }

    public static BigDecimal parse(String text) {
        String digits = text.replaceAll("[^0-9.]", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("No amount found in '" + text + "'");
        }
        return new BigDecimal(digits);
    }

    public static BigDecimal sum(List<BigDecimal> amounts) {
        return amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static String format(BigDecimal amount) {
        return "$" + amount.toPlainString();
    }
}
