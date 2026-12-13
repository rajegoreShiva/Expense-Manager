package com.expensemanager.common.utils;

public class EMUtils {

    /**
     * Converts to lowercase and trims the value
     */
    public static String trimAndLowercase(String value) {
        if (value == null || value.isBlank())
            return null;
        return value.trim().toLowerCase();
    }

    /**
     * Converts to uppercase and trims the value
     */
    public static String trimAndUppercase(String value) {
        if (value == null || value.isBlank())
            return null;
        return value.trim().toUpperCase();
    }
}
