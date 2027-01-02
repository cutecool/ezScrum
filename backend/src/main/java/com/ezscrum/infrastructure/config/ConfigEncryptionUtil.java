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
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES-256-GCM encryption/decryption helper for sensitive configuration values wrapped in {@code ENC(...)}.
 * Master key resolution order:
 * 1. Explicit key ({@code EZSCRUM_CONFIG_KEY} env var or {@code -Dezscrum.config.key=...})
 * 2. PKCS12 KeyStore ({@code config/ezscrum.p12}, alias {@code ezscrum-config-key}) with OS-protected password
 * 3. Legacy key file fallback ({@code EZSCRUM_CONFIG_KEY_FILE} or {@code ./config/master.key}) if KeyStore absent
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
        try {
            return encrypt(plaintext, deriveKey(masterKey));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to derive configuration encryption key", ex);
        }
    }

    public static String encrypt(String plaintext, SecretKey secretKey) {
        if (plaintext == null) {
            return "";
        }
        if (secretKey == null) {
            throw new IllegalStateException("Master encryption key is missing. Initialize config/ezscrum.p12 or set " + ENV_CONFIG_KEY);
        }
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            SECURE_RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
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
        try {
            return decrypt(encryptedValue, deriveKey(masterKey));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to derive configuration decryption key", ex);
        }
    }

    public static String decrypt(String encryptedValue, SecretKey secretKey) {
        if (!isEncrypted(encryptedValue)) {
            return encryptedValue;
        }
        if (secretKey == null) {
            throw new IllegalStateException("Master encryption key is missing. Initialize config/ezscrum.p12 or set " + ENV_CONFIG_KEY);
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
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("Failed to decrypt ENC(...) configuration property. "
                    + "Verify config/ezscrum.p12 or EZSCRUM_CONFIG_KEY matches the encrypted value.", ex);
        }
    }

    public static SecretKey resolveSecretKey(boolean createKeyStoreIfMissing) {
        String sysKey = System.getProperty(SYS_CONFIG_KEY);
        if (sysKey != null && !sysKey.isBlank()) {
            return deriveKeyUnchecked(sysKey.trim());
        }
        String envKey = System.getenv(ENV_CONFIG_KEY);
        if (envKey != null && !envKey.isBlank()) {
            return deriveKeyUnchecked(envKey.trim());
        }
        if (ConfigKeyStoreManager.keyStoreExists() || createKeyStoreIfMissing) {
            return ConfigKeyStoreManager.loadOrCreateSecretKey(createKeyStoreIfMissing);
        }
        // Legacy fallback: read config/master.key if ezscrum.p12 does not exist yet
        String keyFileSetting = System.getenv(ENV_KEY_FILE);
        Path keyPath = Path.of(keyFileSetting != null && !keyFileSetting.isBlank() ? keyFileSetting : DEFAULT_KEY_FILE);
        if (Files.exists(keyPath)) {
            try {
                String content = Files.readString(keyPath, StandardCharsets.UTF_8).trim();
                if (!content.isEmpty()) {
                    return deriveKeyUnchecked(content);
                }
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to read legacy master key file: " + keyPath, ex);
            }
        }
        return null;
    }

    private static SecretKey deriveKeyUnchecked(String masterKey) {
        try {
            return deriveKey(masterKey);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to derive AES key", ex);
        }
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
