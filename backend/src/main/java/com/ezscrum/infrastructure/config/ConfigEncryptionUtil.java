package com.ezscrum.infrastructure.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES-256-GCM encryption/decryption helper for sensitive configuration values wrapped in {@code ENC(...)}.
 * Master key resolution order:
 * 1. Explicit key ({@code EZSCRUM_CONFIG_KEY} env var or {@code -Dezscrum.config.key=...})
 * 2. Local key file ({@code EZSCRUM_CONFIG_KEY_FILE} or {@code ./config/master.key})
 */
public final class ConfigEncryptionUtil {

    public static final String ENC_PREFIX = "ENC(";
    public static final String ENC_SUFFIX = ")";
    public static final String ENV_CONFIG_KEY = "EZSCRUM_CONFIG_KEY";
    public static final String SYS_CONFIG_KEY = "ezscrum.config.key";
    public static final String ENV_KEY_FILE = "EZSCRUM_CONFIG_KEY_FILE";
    public static final String DEFAULT_KEY_FILE = "config/master.key";

    private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private ConfigEncryptionUtil() {
    }

    public static boolean isEncrypted(String value) {
        return value != null
                && value.startsWith(ENC_PREFIX)
                && value.endsWith(ENC_SUFFIX)
                && value.length() > ENC_PREFIX.length() + ENC_SUFFIX.length();
    }

    public static String encrypt(String plaintext, String masterKey) {
        if (plaintext == null) {
            return "";
        }
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            SECURE_RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(masterKey), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            byte[] combined = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);

            return ENC_PREFIX + Base64.getEncoder().encodeToString(combined) + ENC_SUFFIX;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to encrypt configuration property", ex);
        }
    }

    public static String decrypt(String encryptedValue, String masterKey) {
        if (!isEncrypted(encryptedValue)) {
            return encryptedValue;
        }
        String payload = encryptedValue.substring(ENC_PREFIX.length(), encryptedValue.length() - ENC_SUFFIX.length());
        try {
            byte[] combined = Base64.getDecoder().decode(payload.trim());
            if (combined.length <= IV_LENGTH_BYTES) {
                throw new IllegalArgumentException("Invalid encrypted configuration payload");
            }
            byte[] iv = new byte[IV_LENGTH_BYTES];
            byte[] ciphertext = new byte[combined.length - IV_LENGTH_BYTES];
            System.arraycopy(combined, 0, iv, 0, IV_LENGTH_BYTES);
            System.arraycopy(combined, IV_LENGTH_BYTES, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(masterKey), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("Failed to decrypt ENC(...) configuration property. "
                    + "Verify EZSCRUM_CONFIG_KEY or config/master.key matches the encrypted value.", ex);
        }
    }

    public static String resolveMasterKey(boolean createKeyFileIfMissing) {
        String sysKey = System.getProperty(SYS_CONFIG_KEY);
        if (sysKey != null && !sysKey.isBlank()) {
            return sysKey.trim();
        }
        String envKey = System.getenv(ENV_CONFIG_KEY);
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        String keyFileSetting = System.getenv(ENV_KEY_FILE);
        Path keyPath = Path.of(keyFileSetting != null && !keyFileSetting.isBlank() ? keyFileSetting : DEFAULT_KEY_FILE);
        if (Files.exists(keyPath)) {
            try {
                String content = Files.readString(keyPath, StandardCharsets.UTF_8).trim();
                if (!content.isEmpty()) {
                    return content;
                }
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to read master key file: " + keyPath, ex);
            }
        }
        if (createKeyFileIfMissing) {
            byte[] randomKey = new byte[32];
            SECURE_RANDOM.nextBytes(randomKey);
            String generated = Base64.getEncoder().encodeToString(randomKey);
            try {
                if (keyPath.getParent() != null) {
                    Files.createDirectories(keyPath.getParent());
                }
                Files.writeString(keyPath, generated, StandardCharsets.UTF_8);
                return generated;
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to write generated master key file: " + keyPath, ex);
            }
        }
        return null;
    }

    private static SecretKeySpec deriveKey(String masterKey) throws GeneralSecurityException {
        if (masterKey == null || masterKey.isBlank()) {
            throw new IllegalStateException("Master encryption key is missing. Set " + ENV_CONFIG_KEY
                    + " or provide " + DEFAULT_KEY_FILE);
        }
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha256.digest(masterKey.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }
}
