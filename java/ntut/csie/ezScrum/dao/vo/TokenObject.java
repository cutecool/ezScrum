package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.TokenDao;
import ntut.csie.ezScrum.dao.consts.TokenFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;

public class TokenObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(TokenObject.class);
	
	private static final int TOKEN_LENGTH = 60;

	private long objectId = -1;
	private String publicToken = "";
	private String privateToken = "";
	private String platformType = "";
	private long accountObjectId = -1;
	private long createTime = -1;
	private long updateTime = -1;
	
	public static TokenObject get(long id) {
		try {
			return TokenDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in TokenObject: {}", e.getMessage(), e);
		}
		return null;
	}
	
	public static List<TokenObject> getByAccountId(long accountId) {
		try {
			return TokenDao.getInstance().getByAccountId(accountId);
		} catch (DaoCheckException e) {
			logger.error("Error in TokenObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public static TokenObject get(long accountId, String publicToken) {
		List<TokenObject> tokens = getByAccountId(accountId);
		for (TokenObject token : tokens) {
			if (token.getPublicToken().equals(publicToken)) {
				return token;
			}
		}
		return null;
	}
	
	public static TokenObject getByAccountWithPlatform(long accountId, String platformType) {
		try {
			return TokenDao.getInstance().getByAccountWithPlatform(accountId, platformType);
		} catch (DaoCheckException e) {
			logger.error("Error in TokenObject: {}", e.getMessage(), e);
		}
		return null;
	}

	public void setObjectId(long objectId) {
		this.objectId = objectId;
	}

	public void setPublicToken(String publicToken) {
		this.publicToken = publicToken;
	}

	public void setPrivateToken(String privateToken) {
		this.privateToken = privateToken;
	}

	public void setPlatformType(String platformType) {
		this.platformType = platformType;
	}

	public void setAccountObjectId(long accountObjectId) {
		this.accountObjectId = accountObjectId;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

	public void setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
	}

	public long getObjectId() {
		return objectId;
	}

	public long getAccountObjectId() {
		return accountObjectId;
	}

	public String getPublicToken() {
		return publicToken;
	}

	public String getPrivateToken() {
		return privateToken;
	}
	
	public String getPlatformType() {
		return platformType;
	}
	
	public long getCreateTime() {
		return createTime;
	}
	
	public long getUpdateTime() {
		return updateTime;
	}

	public String getDisposableToken(long timestamp) {
		try {
			return genDisposable(publicToken, privateToken, timestamp);
		} catch (Exception e) {
			return "ERROR_ON_GEN_DISPOSABLE_TOKEN";
		}
	}

	public void rehash() {
		publicToken = randomString(TOKEN_LENGTH);
		privateToken = randomString(TOKEN_LENGTH);
		if(exist()){
			save();
		}
	}

	@Override
	public void save() {
		if (!samePlatformExist()) {
			doCreate();
		} else {
			doUpdate();
		}
	}

	@Override
	public void reload() {
		try {
			TokenObject token = TokenDao.getInstance().get(objectId);
			resetData(token);
		} catch (DaoCheckException ex) {
			logger.error("Error in TokenObject: {}", ex.getMessage(), ex);
		}
	}

	@Override
	public boolean delete() {
		return TokenDao.getInstance().delete(objectId);
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject object = new JSONObject();
		object.put(TokenFieldConsts.ACCOUNT_OBJECT_ID, accountObjectId);
		object.put(TokenFieldConsts.PUBLIC_TOKEN, publicToken);
		object.put(TokenFieldConsts.PRIVATE_TOKEN, privateToken);
		object.put(TokenFieldConsts.PLATFORM_TYPE, platformType);
		object.put(TokenFieldConsts.CREATE_TIME, createTime);
		object.put(TokenFieldConsts.UPDATE_TIME, updateTime);
		return object;
	}

	@Override
	public String toString() {
		try {
			return toJSON().toString();
		} catch (JSONException e) {
			return "";
		}
	}

	private void resetData(TokenObject token) {
		accountObjectId = token.getAccountObjectId();
		publicToken = token.getPublicToken();
		privateToken = token.getPrivateToken();
		platformType = token.getPlatformType();
		createTime = token.getCreateTime();
		updateTime = token.getUpdateTime();
	}

	private void doCreate() {
		objectId = TokenDao.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		updateTime = System.currentTimeMillis();
		TokenDao.getInstance().update(this);
	}

	private boolean exist() {
		try {
			TokenObject token = TokenDao.getInstance().get(objectId);
			return token != null;
		} catch (DaoCheckException ex) {
			logger.error("Error in TokenObject: {}", ex.getMessage(), ex);
		}
		return false;
	}
	
	private boolean samePlatformExist() {
		TokenObject token = getByAccountWithPlatform(accountObjectId, platformType);
		return token != null;
	}

	private String randomString(int length) {
		String candicates = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
		Random random = new Random();
		StringBuilder stringBuilder = new StringBuilder(length);
		for (int i = 0; i < length; i++)
			stringBuilder.append(candicates.charAt(random.nextInt(candicates
					.length())));
		return stringBuilder.toString();
	}
	
	private static String genDisposable(String publicToken,
			String privateToken, long timestamp) throws NoSuchAlgorithmException {
		String plainCode = new StringBuilder().append(publicToken).append(privateToken).append(timestamp).toString();
		byte[] bytesOfMessage = plainCode.getBytes(StandardCharsets.UTF_8);
		MessageDigest md = MessageDigest.getInstance("SHA-1");
		byte[] digest = md.digest(bytesOfMessage);
		return byteArrayToHexString(digest);
	}
	
	private static String byteArrayToHexString(byte[] b) {
	  StringBuilder result = new StringBuilder();
	  for (int i=0; i < b.length; i++) {
	    result.append(Integer.toString( ( b[i] & 0xff ) + 0x100, 16).substring( 1 ));
	  }
	  return result.toString();
	}
}
