package com.toyfactory.util;

import java.text.DecimalFormat;

public class CurrencyFormatter {
    private static final DecimalFormat FORMATTER = new DecimalFormat("'Rs.' #,##0");

    public static String format(double amount) {
        return FORMATTER.format(amount);
    }

    public static String formatWithDecimals(double amount) {
        DecimalFormat formatterWithDecimals = new DecimalFormat("'Rs.' #,##0.00");
        return formatterWithDecimals.format(amount);
    }
}
