package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.TokenFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.TokenObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class TokenDao extends AbstractDao<TokenObject, TokenObject> {
	
	private static TokenDao sInstance = null;

	public static TokenDao getInstance() {
		if (sInstance == null) {
			sInstance = new TokenDao();
		}
		return sInstance;
	}

	@Override
	public long create(TokenObject token) {
		long currentTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet(); 
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(TokenFieldConsts.ACCOUNT_OBJECT_ID, token.getAccountObjectId());
		valueSet.addInsertValue(TokenFieldConsts.PUBLIC_TOKEN, token.getPublicToken());
		valueSet.addInsertValue(TokenFieldConsts.PRIVATE_TOKEN, token.getPrivateToken());
		valueSet.addInsertValue(TokenFieldConsts.PLATFORM_TYPE, token.getPlatformType());
		valueSet.addInsertValue(TokenFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(TokenFieldConsts.UPDATE_TIME, currentTime);
		
		return executeInsertSafe(valueSet.getPreparedInsertQuery());
	}
	
	public List<TokenObject> getByAccountId(long accountObjectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TokenFieldConsts.ACCOUNT_OBJECT_ID, accountObjectId);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<TokenObject> tokens = new ArrayList<>();
			while (result.next()) {
				tokens.add(convert(result));
			}
			return tokens;
		});
	}

	public TokenObject getByAccountWithPlatform(long accountObjectId, String platformType) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TokenFieldConsts.ACCOUNT_OBJECT_ID, accountObjectId);
		valueSet.addTextFieldEqualCondition(TokenFieldConsts.PLATFORM_TYPE, platformType);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
	}

	@Override
	public TokenObject get(long tokenObjectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet(); 
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TokenFieldConsts.OBJECT_ID, tokenObjectId);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
	}

	@Override
	public boolean update(TokenObject token) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet(); 
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TokenFieldConsts.ACCOUNT_OBJECT_ID, token.getAccountObjectId());
		valueSet.addTextFieldEqualCondition(TokenFieldConsts.PLATFORM_TYPE, token.getPlatformType());
		valueSet.addInsertValue(TokenFieldConsts.PUBLIC_TOKEN, token.getPublicToken());
		valueSet.addInsertValue(TokenFieldConsts.PRIVATE_TOKEN, token.getPrivateToken());
		valueSet.addInsertValue(TokenFieldConsts.UPDATE_TIME, updateTime);

		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
	}

	@Override
	public boolean delete(long objectId) {
		IQueryValueSet valueSet = new MySQLQuerySet(); 
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TokenFieldConsts.OBJECT_ID, objectId);
		
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}
	
	private TokenObject convert(ResultSet result) throws SQLException {
		TokenObject token = new TokenObject();
		token.setObjectId(result.getLong(TokenFieldConsts.OBJECT_ID));
		token.setAccountObjectId(result.getLong(TokenFieldConsts.ACCOUNT_OBJECT_ID));
		token.setPublicToken(result.getString(TokenFieldConsts.PUBLIC_TOKEN));
		token.setPrivateToken(result.getString(TokenFieldConsts.PRIVATE_TOKEN));
		token.setPlatformType(result.getString(TokenFieldConsts.PLATFORM_TYPE));
		token.setCreateTime(result.getLong(TokenFieldConsts.CREATE_TIME));
		token.setUpdateTime(result.getLong(TokenFieldConsts.UPDATE_TIME));
		return token;
	}
}
