package com.moritasoft.morita_pet_crm_api.utils;

import java.util.regex.Pattern;

public final class RequestSanitizers {

    private static final Pattern PHONE_SEPARATORS = Pattern.compile("[\\s().-]");

    private RequestSanitizers() {
    }

    public static String strip(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }

    public static String sanitizePhoneNumber(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return PHONE_SEPARATORS
                .matcher(value.strip())
                .replaceAll("");
    }

}
