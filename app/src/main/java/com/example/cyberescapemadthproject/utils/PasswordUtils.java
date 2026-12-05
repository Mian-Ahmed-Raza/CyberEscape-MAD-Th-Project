package com.example.cyberescapemadthproject.utils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password utility class providing PBKDF2WithHmacSHA256 password hashing.
 * Upgraded to 65,536 iterations for enhanced security, with fallback support for legacy 10,000 iteration accounts.
 */
public class PasswordUtils {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int DEFAULT_ITERATIONS = 65536; // Stronger current iteration count
    private static final int LEGACY_ITERATIONS = 10000;  // Backward compatibility for existing users
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    /**
     * Generates a cryptographically secure 16-byte salt returned in Hex format.
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return bytesToHex(salt);
    }

    /**
     * Hashes a raw password string using PBKDF2WithHmacSHA256 with default iterations (65,536).
     */
    public static String hashPassword(String password, String saltHex) {
        return hashPasswordWithIterations(password, saltHex, DEFAULT_ITERATIONS);
    }

    private static String hashPasswordWithIterations(String password, String saltHex, int iterations) {
        if (password == null || saltHex == null) {
            return null;
        }
        try {
            byte[] salt = hexToBytes(saltHex);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Verifies password against stored hash, supporting both new (65,536) and legacy (10,000) iterations.
     */
    public static boolean verifyPassword(String inputPassword, String storedHash, String storedSalt) {
        if (inputPassword == null || storedHash == null || storedSalt == null) {
            return false;
        }
        // Try new iteration count
        String calculatedHash = hashPasswordWithIterations(inputPassword, storedSalt, DEFAULT_ITERATIONS);
        if (storedHash.equals(calculatedHash)) {
            return true;
        }
        // Fallback to legacy 10,000 iterations for existing accounts
        String legacyHash = hashPasswordWithIterations(inputPassword, storedSalt, LEGACY_ITERATIONS);
        return storedHash.equals(legacyHash);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
