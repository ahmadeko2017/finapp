package com.example.finapp.util;

/**
 * Utility class to mask sensitive data before logging or displaying.
 * Ensures PII (Personally Identifiable Information) compliance.
 */
public final class DataMaskingUtil {

    // Karakter yang digunakan untuk masking
    private static final String MASK_CHAR = "*";

    // Konstruktor private karena ini adalah utility class
    private DataMaskingUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Menerapkan masking standar pada ID sensitif (misalnya, Nomor Akun, Kartu Kredit).
     * Menampilkan 4 karakter terakhir dan masking sisanya.
     * Contoh: "1234567890123456" -> "************3456"
     * * @param sensitiveId String ID yang sensitif (misalnya, nomor kartu).
     * @return String yang sudah di-masking.
     */
    public static String maskSensitiveId(String sensitiveId) {
        if (sensitiveId == null || sensitiveId.length() <= 4) {
            // Jika null atau terlalu pendek, masking seluruhnya
            return MASK_CHAR.repeat(sensitiveId != null ? sensitiveId.length() : 0);
        }

        int length = sensitiveId.length();
        String lastFour = sensitiveId.substring(length - 4);

        // Buat string masking sepanjang (panjang total - 4)
        String maskedPrefix = MASK_CHAR.repeat(length - 4);

        return maskedPrefix + lastFour;
    }

    /**
     * Menerapkan masking pada alamat email.
     * Menampilkan karakter pertama dari username, masking sisanya, dan mempertahankan domain.
     * Contoh: "user.finapp@example.com" -> "u**********@example.com"
     * * @param email Alamat email yang sensitif.
     * @return String email yang sudah di-masking.
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return MASK_CHAR.repeat(email != null ? email.length() : 0);
        }

        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];

        if (username.length() <= 1) {
            // Jika username terlalu pendek (misalnya "a@"), masking seluruhnya
            return MASK_CHAR.repeat(username.length()) + "@" + domain;
        } else {
            // Tampilkan karakter pertama, lalu masking sisanya
            String firstChar = username.substring(0, 1);
            String maskedUsername = firstChar + MASK_CHAR.repeat(username.length() - 1);
            return maskedUsername + "@" + domain;
        }
    }

    /**
     * Mengembalikan string placeholder untuk data yang tidak boleh dicatat sama sekali.
     */
    public static String getPasswordMask() {
        return "[PASSWORD_HASHED_OR_REDACTED]";
    }
}