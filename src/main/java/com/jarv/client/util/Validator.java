package com.jarv.client.util;

public class Validator {


    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidName(String value) {
        return value.trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]+");
    }

    public static boolean isValidPhone(String value) {
        return value.trim().matches("[0-9+]{9,15}");
    }

    public static boolean isValidEmail(String value) {
        return value.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }
}

