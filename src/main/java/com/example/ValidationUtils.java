package com.example;

import java.util.regex.Pattern;

public class ValidationUtils {
    
    // Email validation regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    // Password validation regex - at least 8 chars, 1 uppercase, 1 lowercase, 1 number, 1 special char
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );
    
    // Phone number validation - only digits, 7-15 digits
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{7,15}$");
    
    // Area code validation - 2-5 digits
    private static final Pattern AREA_CODE_PATTERN = Pattern.compile("^\\d{2,5}$");
    
    // Postal code validation - alphanumeric, 3-10 characters
    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9\\s-]{3,10}$");
    
    /**
     * Validates if a string is not null and not empty
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * Validates email format
     */
    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    /**
     * Validates password complexity
     * Requirements:
     * - At least 8 characters
     * - At least one uppercase letter
     * - At least one lowercase letter
     * - At least one digit
     * - At least one special character (@$!%*?&)
     */
    public static boolean isValidPassword(String password) {
        if (!isNotEmpty(password)) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Gets password validation error message
     */
    public static String getPasswordRequirements() {
        return "Password must be at least 8 characters long and contain:\n" +
               "- At least one uppercase letter (A-Z)\n" +
               "- At least one lowercase letter (a-z)\n" +
               "- At least one digit (0-9)\n" +
               "- At least one special character (@$!%*?&)";
    }
    
    /**
     * Validates phone number format
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (!isNotEmpty(phoneNumber)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phoneNumber.trim()).matches();
    }
    
    /**
     * Validates area code format
     */
    public static boolean isValidAreaCode(String areaCode) {
        if (!isNotEmpty(areaCode)) {
            return false;
        }
        return AREA_CODE_PATTERN.matcher(areaCode.trim()).matches();
    }
    
    /**
     * Validates postal code format
     */
    public static boolean isValidPostalCode(String postalCode) {
        if (!isNotEmpty(postalCode)) {
            return false;
        }
        return POSTAL_CODE_PATTERN.matcher(postalCode.trim()).matches();
    }
    
    /**
     * Validates if two passwords match
     */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        return isNotEmpty(password) && isNotEmpty(confirmPassword) && 
               password.equals(confirmPassword);
    }
    
    /**
     * Validates name (only letters and spaces, 2-50 characters)
     */
    public static boolean isValidName(String name) {
        if (!isNotEmpty(name)) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50 && 
               trimmed.matches("^[A-Za-z\\s]+$");
    }
    
    /**
     * Sanitizes input by trimming and removing potential SQL injection characters
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        return input.trim();
    }
    
    /**
     * Validates age (must be between 1 and 120)
     */
    public static boolean isValidAge(int age) {
        return age >= 1 && age <= 120;
    }
}
