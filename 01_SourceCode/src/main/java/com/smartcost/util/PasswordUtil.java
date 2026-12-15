/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Locale;

public final class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Menghasilkan password hash dengan format "saltHex:hashHex" (SHA-256 + salt).
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);

        String saltHex = toHex(salt);
        String hashHex = sha256Hex(saltHex + plainPassword);
        return saltHex + ":" + hashHex;
    }

    /**
     * Memverifikasi password plain terhadap storedHash.
     * Mendukung format "saltHex:hashHex" maupun SHA-256 hex polos (untuk data dummy/seed).
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }

        String normalizedStored = storedHash.trim().toLowerCase(Locale.ROOT);
        String computedHex;

        int separatorIdx = normalizedStored.indexOf(':');
        if (separatorIdx > 0) {
            String saltHex = normalizedStored.substring(0, separatorIdx);
            String expectedHashHex = normalizedStored.substring(separatorIdx + 1);
            computedHex = sha256Hex(saltHex + plainPassword);
            return constantTimeEquals(computedHex, expectedHashHex);
        } else {
            computedHex = sha256Hex(plainPassword);
            return constantTimeEquals(computedHex, normalizedStored);
        }
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }
}

