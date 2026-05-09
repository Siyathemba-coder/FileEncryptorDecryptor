package com.fileencryptor;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Derives an AES-128 SecretKey from a user-supplied password
 * using SHA-256 hashing (first 16 bytes = 128 bits).
 *
 * Future improvement: replace with PBKDF2WithHmacSHA256 + salt for
 * stronger resistance against brute-force attacks.
 */
public class KeyDerivation {

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final String KEY_ALGORITHM  = "AES";
    private static final int    AES_KEY_BYTES  = 16;  // 128 bits

    /**
     * Derives a 128-bit AES SecretKey from the given password.
     *
     * @param password the user-supplied password (must not be null or empty)
     * @return a SecretKey suitable for AES-128 operations
     * @throws RuntimeException if the JVM does not support SHA-256 (should never happen)
     */
    public static SecretKey deriveKey(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password must not be null or empty.");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hash = digest.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            // Truncate to 16 bytes for AES-128
            byte[] keyBytes = Arrays.copyOf(hash, AES_KEY_BYTES);
            return new SecretKeySpec(keyBytes, KEY_ALGORITHM);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available on this JVM.", e);
        }
    }
}
