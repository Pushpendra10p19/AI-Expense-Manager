package com.pushpendra.expensemanager.infrastructure.security;

import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.pushpendra.expensemanager.application.port.PasswordHasher;

public final class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256"; private static final int ITERATIONS = 210_000; private static final int KEY_LENGTH = 256;
    @Override public String hash(String rawPassword) { byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt); byte[] hash = derive(rawPassword.toCharArray(), salt, ITERATIONS); return "PBKDF2$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash); }
    @Override public boolean matches(String rawPassword, String encoded) { try { String[] parts = encoded.split("\\$"); byte[] expected = Base64.getDecoder().decode(parts[3]); byte[] actual = derive(rawPassword.toCharArray(), Base64.getDecoder().decode(parts[2]), Integer.parseInt(parts[1])); return java.security.MessageDigest.isEqual(actual, expected); } catch (RuntimeException exception) { return false; } }
    private byte[] derive(char[] password, byte[] salt, int iterations) { try { return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(new PBEKeySpec(password, salt, iterations, KEY_LENGTH)).getEncoded(); } catch (Exception exception) { throw new IllegalStateException("Password hashing failed", exception); } }
}
