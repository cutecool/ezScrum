package ntut.csie.ezScrum.util;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EncryptUtil {
	
	private static final Logger logger = LoggerFactory.getLogger(EncryptUtil.class);
	private static final String PBKDF2_PREFIX = "$pbkdf2-sha256$";
	private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int PBKDF2_ITERATIONS = 65536;
	private static final int SALT_BYTES = 16;
	private static final int HASH_BITS = 256;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private EncryptUtil() {}
	
	public static String getMd5(String str) {
		String encryptStr = "";
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte[] strDigest = md.digest(str.getBytes(StandardCharsets.UTF_8));
			BigInteger number = new BigInteger(1, strDigest);
			encryptStr = number.toString(16);
		} catch (Exception ex) {
			logger.debug("Failed to encrypt password. ex: {}", ex.getMessage(), ex);
		}
		return encryptStr;
	}

	public static String getMd5Padded(String str) {
		String hex = getMd5(str);
		if (hex.isEmpty()) {
			return hex;
		}
		StringBuilder sb = new StringBuilder(32);
		for (int i = hex.length(); i < 32; i++) {
			sb.append('0');
		}
		sb.append(hex);
		return sb.toString();
	}

	public static String hashPassword(String rawPassword) {
		if (rawPassword == null) {
			return "";
		}
		if (rawPassword.startsWith(PBKDF2_PREFIX)) {
			return rawPassword;
		}
		try {
			byte[] salt = new byte[SALT_BYTES];
			SECURE_RANDOM.nextBytes(salt);
			byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS);
			return PBKDF2_PREFIX + PBKDF2_ITERATIONS + "$"
					+ Base64.getEncoder().encodeToString(salt) + "$"
					+ Base64.getEncoder().encodeToString(hash);
		} catch (Exception ex) {
			logger.error("Failed to hash password with PBKDF2, falling back to MD5", ex);
			return getMd5(rawPassword);
		}
	}

	public static boolean needsRehash(String storedHash) {
		return storedHash != null && !storedHash.startsWith(PBKDF2_PREFIX);
	}

	public static boolean verifyPassword(String rawOrHashedInput, String storedHash) {
		if (rawOrHashedInput == null || storedHash == null || storedHash.isEmpty()) {
			return false;
		}
		if (storedHash.startsWith(PBKDF2_PREFIX)) {
			String[] parts = storedHash.substring(PBKDF2_PREFIX.length()).split("\\$");
			if (parts.length != 3) {
				return false;
			}
			try {
				int iterations = Integer.parseInt(parts[0]);
				byte[] salt = Base64.getDecoder().decode(parts[1]);
				byte[] expectedHash = Base64.getDecoder().decode(parts[2]);
				byte[] actualHash = pbkdf2(rawOrHashedInput.toCharArray(), salt, iterations, expectedHash.length * 8);
				return MessageDigest.isEqual(actualHash, expectedHash);
			} catch (Exception ex) {
				logger.warn("Failed to verify PBKDF2 password hash", ex);
				return false;
			}
		}
		byte[] storedBytes = storedHash.getBytes(StandardCharsets.UTF_8);
		if (MessageDigest.isEqual(rawOrHashedInput.getBytes(StandardCharsets.UTF_8), storedBytes)) {
			return true;
		}
		if (MessageDigest.isEqual(getMd5(rawOrHashedInput).getBytes(StandardCharsets.UTF_8), storedBytes)) {
			return true;
		}
		return MessageDigest.isEqual(getMd5Padded(rawOrHashedInput).getBytes(StandardCharsets.UTF_8), storedBytes);
	}

	private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLengthBits) throws Exception {
		PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLengthBits);
		try {
			SecretKeyFactory skf = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
			return skf.generateSecret(spec).getEncoded();
		} finally {
			spec.clearPassword();
		}
	}
}
