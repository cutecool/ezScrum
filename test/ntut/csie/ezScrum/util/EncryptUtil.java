package ntut.csie.ezScrum.util;

import java.math.BigInteger;
import java.security.MessageDigest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EncryptUtil {
	
	private static Logger logger = LoggerFactory.getLogger(EncryptUtil.class);

	private EncryptUtil() {}
	
	public static String getMd5(String str) {
		String encryptStr = "";
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte []strDigest = md.digest(str.getBytes());
			BigInteger number = new BigInteger(1, strDigest);
			encryptStr = number.toString(16);
		} catch (Exception ex) {
			logger.debug("Failed to encrypt password. ex: {}", ex.getMessage(), ex);
		}
		return encryptStr;
	}
}
