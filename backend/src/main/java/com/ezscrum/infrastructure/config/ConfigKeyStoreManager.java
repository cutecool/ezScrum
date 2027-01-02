package com.ezscrum.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.EnumSet;
import java.util.Locale;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * Manages the per-host PKCS12 KeyStore ({@code config/ezscrum.p12}) storing the AES-256
 * configuration master key ({@code SecretKeyEntry}, alias {@code ezscrum-config-key})
 * and ready to share the same KeyStore for future HTTPS TLS certificates ({@code ezscrum-tls}).
 *
 * <p>KeyStore password resolution order (never hardcoded in source/JAR):
 * <ol>
 *   <li>System property {@code -Dezscrum.keystore.password}</li>
 *   <li>Password file {@code EZSCRUM_KEYSTORE_PASSWORD_FILE} / {@code -Dezscrum.keystore.password.file}
 *       (compatible with Docker Secrets and systemd LoadCredential)</li>
 *   <li>Environment variable {@code EZSCRUM_KEYSTORE_PASSWORD}</li>
 *   <li>OS-protected per-host password file outside {@code config/}:
 *       Windows DPAPI ({@code %LOCALAPPDATA%\ezScrum\keystore.dpapi}) or
 *       POSIX {@code chmod 600} ({@code ~/.ezscrum/keystore.pass})</li>
 * </ol>
 */
public final class ConfigKeyStoreManager {

    public static final String KEYSTORE_TYPE = "PKCS12";
    public static final String ENV_KEYSTORE_FILE = "EZSCRUM_KEYSTORE_FILE";
    public static final String SYS_KEYSTORE_FILE = "ezscrum.keystore.file";
    public static final String DEFAULT_KEYSTORE_FILE = "config/ezscrum.p12";

    public static final String ENV_KEYSTORE_ALIAS = "EZSCRUM_KEYSTORE_ALIAS";
    public static final String SYS_KEYSTORE_ALIAS = "ezscrum.keystore.alias";
    public static final String DEFAULT_KEYSTORE_ALIAS = "ezscrum-config-key";

    public static final String ENV_KEYSTORE_PASSWORD = "EZSCRUM_KEYSTORE_PASSWORD";
    public static final String SYS_KEYSTORE_PASSWORD = "ezscrum.keystore.password";
    public static final String ENV_KEYSTORE_PASSWORD_FILE = "EZSCRUM_KEYSTORE_PASSWORD_FILE";
    public static final String SYS_KEYSTORE_PASSWORD_FILE = "ezscrum.keystore.password.file";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private ConfigKeyStoreManager() {
    }

    public static Path resolveKeyStorePath() {
        String prop = System.getProperty(SYS_KEYSTORE_FILE);
        if (prop != null && !prop.isBlank()) {
            return Path.of(prop.trim());
        }
        String env = System.getenv(ENV_KEYSTORE_FILE);
        if (env != null && !env.isBlank()) {
            return Path.of(env.trim());
        }
        return Path.of(DEFAULT_KEYSTORE_FILE);
    }

    public static String resolveKeyAlias() {
        String prop = System.getProperty(SYS_KEYSTORE_ALIAS);
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv(ENV_KEYSTORE_ALIAS);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return DEFAULT_KEYSTORE_ALIAS;
    }

    public static boolean keyStoreExists() {
        return Files.exists(resolveKeyStorePath());
    }

    /**
     * Loads the AES-256 {@link SecretKey} from the PKCS12 KeyStore, optionally creating
     * a new per-host KeyStore and OS-protected password on first setup.
     */
    public static SecretKey loadOrCreateSecretKey(boolean createIfMissing) {
        return loadOrCreateSecretKey(resolveKeyStorePath(), resolveKeyAlias(), null, createIfMissing);
    }

    public static SecretKey loadOrCreateSecretKey(Path keyStorePath, String alias,
                                                  char[] explicitPassword, boolean createIfMissing) {
        boolean exists = Files.exists(keyStorePath);
        if (!exists && !createIfMissing) {
            return null;
        }

        char[] storePassword = (explicitPassword != null && explicitPassword.length > 0)
                ? explicitPassword
                : resolveStorePassword(createIfMissing);
        if (storePassword == null || storePassword.length == 0) {
            throw new IllegalStateException("KeyStore password is missing for " + keyStorePath
                    + ". Set " + ENV_KEYSTORE_PASSWORD_FILE + " or " + ENV_KEYSTORE_PASSWORD
                    + ", or initialize on this host with --init-keystore.");
        }

        try {
            KeyStore ks = KeyStore.getInstance(KEYSTORE_TYPE);
            if (exists) {
                try (InputStream in = Files.newInputStream(keyStorePath)) {
                    ks.load(in, storePassword);
                }
                if (ks.containsAlias(alias)) {
                    KeyStore.ProtectionParameter prot = new KeyStore.PasswordProtection(storePassword);
                    KeyStore.Entry entry = ks.getEntry(alias, prot);
                    if (entry instanceof KeyStore.SecretKeyEntry secretEntry) {
                        return secretEntry.getSecretKey();
                    }
                    throw new IllegalStateException("KeyStore alias '" + alias + "' is not a SecretKeyEntry");
                }
                if (!createIfMissing) {
                    throw new IllegalStateException("KeyStore " + keyStorePath + " does not contain alias: " + alias);
                }
            } else {
                ks.load(null, storePassword);
            }

            // Generate a fresh 256-bit AES key and save into PKCS12 KeyStore
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256, SECURE_RANDOM);
            SecretKey secretKey = keyGen.generateKey();

            KeyStore.SecretKeyEntry entry = new KeyStore.SecretKeyEntry(secretKey);
            ks.setEntry(alias, entry, new KeyStore.PasswordProtection(storePassword));

            if (keyStorePath.getParent() != null) {
                Files.createDirectories(keyStorePath.getParent());
            }
            try (OutputStream out = Files.newOutputStream(keyStorePath)) {
                ks.store(out, storePassword);
            }
            restrictPosixPermissionsIfSupported(keyStorePath);
            return secretKey;
        } catch (GeneralSecurityException | IOException ex) {
            throw new IllegalStateException("Failed to access PKCS12 KeyStore at " + keyStorePath + ": " + ex.getMessage(), ex);
        }
    }

    public static char[] resolveStorePassword(boolean createIfMissing) {
        String sysPass = System.getProperty(SYS_KEYSTORE_PASSWORD);
        if (sysPass != null && !sysPass.isBlank()) {
            return sysPass.trim().toCharArray();
        }
        Path passwordFile = resolveExplicitPasswordFile();
        if (passwordFile != null) {
            return readPasswordFile(passwordFile);
        }
        String envPass = System.getenv(ENV_KEYSTORE_PASSWORD);
        if (envPass != null && !envPass.isBlank()) {
            return envPass.trim().toCharArray();
        }

        // Default OS-protected per-host password file (outside ezScrum/config/)
        Path osProtectedFile = resolveDefaultOsProtectedPasswordPath();
        if (Files.exists(osProtectedFile)) {
            return readOsProtectedPassword(osProtectedFile);
        }
        if (createIfMissing) {
            byte[] randomBytes = new byte[32];
            SECURE_RANDOM.nextBytes(randomBytes);
            String generated = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
            writeOsProtectedPassword(osProtectedFile, generated);
            return generated.toCharArray();
        }
        return null;
    }

    private static Path resolveExplicitPasswordFile() {
        String sysFile = System.getProperty(SYS_KEYSTORE_PASSWORD_FILE);
        if (sysFile != null && !sysFile.isBlank()) {
            return Path.of(sysFile.trim());
        }
        String envFile = System.getenv(ENV_KEYSTORE_PASSWORD_FILE);
        if (envFile != null && !envFile.isBlank()) {
            return Path.of(envFile.trim());
        }
        return null;
    }

    private static Path resolveDefaultOsProtectedPasswordPath() {
        if (isWindows()) {
            String localAppData = System.getenv("LOCALAPPDATA");
            if (localAppData != null && !localAppData.isBlank()) {
                return Path.of(localAppData, "ezScrum", "keystore.dpapi");
            }
            return Path.of(System.getProperty("user.home"), ".ezscrum", "keystore.dpapi");
        }
        return Path.of(System.getProperty("user.home"), ".ezscrum", "keystore.pass");
    }

    private static char[] readPasswordFile(Path path) {
        if (!Files.exists(path)) {
            throw new IllegalStateException("KeyStore password file not found: " + path);
        }
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                throw new IllegalStateException("KeyStore password file is empty: " + path);
            }
            return content.toCharArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read KeyStore password file: " + path, ex);
        }
    }

    private static char[] readOsProtectedPassword(Path path) {
        if (isWindows() && path.getFileName().toString().endsWith(".dpapi")) {
            return unprotectWithWindowsDpapi(path).toCharArray();
        }
        return readPasswordFile(path);
    }

    private static void writeOsProtectedPassword(Path path, String password) {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            if (isWindows() && path.getFileName().toString().endsWith(".dpapi")) {
                protectWithWindowsDpapi(path, password);
            } else {
                Files.writeString(path, password, StandardCharsets.UTF_8);
                restrictPosixPermissionsIfSupported(path);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store OS-protected KeyStore password at " + path, ex);
        }
    }

    private static void protectWithWindowsDpapi(Path path, String plaintext) throws IOException {
        String encodedPath = Base64.getEncoder().encodeToString(path.toAbsolutePath().toString().getBytes(StandardCharsets.UTF_8));
        String encodedSecret = Base64.getEncoder().encodeToString(plaintext.getBytes(StandardCharsets.UTF_8));
        String script = "$ErrorActionPreference='Stop';"
                + "Add-Type -AssemblyName System.Security;"
                + "$p=[System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($env:EZ_DPAPI_PATH));"
                + "$b=[Convert]::FromBase64String($env:EZ_DPAPI_SECRET);"
                + "$enc=[System.Security.Cryptography.ProtectedData]::Protect($b,$null,[System.Security.Cryptography.DataProtectionScope]::CurrentUser);"
                + "[System.IO.File]::WriteAllText($p,[Convert]::ToBase64String($enc));";
        ProcessBuilder pb = new ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-Command", script);
        pb.environment().put("EZ_DPAPI_PATH", encodedPath);
        pb.environment().put("EZ_DPAPI_SECRET", encodedSecret);
        pb.redirectErrorStream(true);
        try {
            Process proc = pb.start();
            String output = new String(proc.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int code = proc.waitFor();
            if (code != 0) {
                throw new IllegalStateException("Windows DPAPI protect failed (exit " + code + "): " + output.trim());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during Windows DPAPI protect", ex);
        }
    }

    private static String unprotectWithWindowsDpapi(Path path) {
        String encodedPath = Base64.getEncoder().encodeToString(path.toAbsolutePath().toString().getBytes(StandardCharsets.UTF_8));
        String script = "$ErrorActionPreference='Stop';"
                + "Add-Type -AssemblyName System.Security;"
                + "$p=[System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($env:EZ_DPAPI_PATH));"
                + "$enc=[Convert]::FromBase64String((Get-Content -Raw -Path $p).Trim());"
                + "$b=[System.Security.Cryptography.ProtectedData]::Unprotect($enc,$null,[System.Security.Cryptography.DataProtectionScope]::CurrentUser);"
                + "[Console]::Out.Write([Convert]::ToBase64String($b));";
        ProcessBuilder pb = new ProcessBuilder("powershell", "-NoProfile", "-NonInteractive", "-Command", script);
        pb.environment().put("EZ_DPAPI_PATH", encodedPath);
        pb.redirectErrorStream(true);
        try {
            Process proc = pb.start();
            String output = new String(proc.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            int code = proc.waitFor();
            if (code != 0) {
                throw new IllegalStateException("Windows DPAPI unprotect failed (exit " + code + "): " + output);
            }
            return new String(Base64.getDecoder().decode(output), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to invoke Windows DPAPI unprotect", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during Windows DPAPI unprotect", ex);
        }
    }

    private static void restrictPosixPermissionsIfSupported(Path path) {
        try {
            Files.setPosixFilePermissions(path, EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Non-POSIX filesystem (Windows NTFS)
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }
}
