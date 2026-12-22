
package com.cyberwatch;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {
    public static boolean verifyPassword(
        String password, String storedHash) throws Exception {

    String[] parts = storedHash.split(":");

    byte[] salt = Base64.getDecoder().decode(parts[0]);

    PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            600000,
            256
    );

    SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

    byte[] hash = factory.generateSecret(spec).getEncoded();

    spec.clearPassword();

    String enteredHash =
            Base64.getEncoder().encodeToString(hash);

    return enteredHash.equals(parts[1]);
}

    public static String hashPassword(String password) throws Exception {

        // Generate a random salt
        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        // Configure PBKDF2
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                600000,
                256
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        // Combine salt and hash
        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }
}
