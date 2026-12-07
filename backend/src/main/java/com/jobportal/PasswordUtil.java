
package com.jobportal;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    // Generate a secure password hash during registration
    public static String hashPassword(String password) throws Exception {

        // Generate a random salt
        byte[] salt = new byte[16];

        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        // Convert password into a secure hash
        KeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            65536,
            256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        // Store salt and hash together
        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Verify password during login
    public static boolean verifyPassword(
            String password,
            String storedPassword) throws Exception {

        // Separate salt and hash
        String[] parts = storedPassword.split(":");

        if (parts.length != 2) {
            return false;
        }

        // Decode salt and stored hash
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] storedHash = Base64.getDecoder().decode(parts[1]);

        // Hash the entered password using the same salt
        KeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            65536,
            256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] enteredHash = factory.generateSecret(spec).getEncoded();

        // Compare hashes securely
        return MessageDigest.isEqual(storedHash, enteredHash);
    }
}
