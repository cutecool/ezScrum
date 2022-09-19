package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.TokenObject;

public class TokenDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(TokenDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
	}
	
	@Test
	public void Should_CreateSuccess_When_CreateToken() {
		// Given
		final long accountObjectId = 123;
		final String platformType = "android";
		
		TokenObject token = new TokenObject();
		token.setAccountObjectId(accountObjectId);
		token.setPlatformType(platformType);
		token.rehash();
		
		// When
		long id = TokenDao.getInstance().create(token);
		
		// Then
		TokenObject tokenFromDB = getTokenById(id);
		assertEquals(1, tokenFromDB.getObjectId());
		assertEquals(accountObjectId, tokenFromDB.getAccountObjectId());
		assertEquals(platformType, tokenFromDB.getPlatformType());
		assertFalse(tokenFromDB.getPublicToken().isEmpty());
		assertFalse(tokenFromDB.getPrivateToken().isEmpty());
		assertTrue(tokenFromDB.getCreateTime() > 0);
		assertTrue(tokenFromDB.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetOneToken_When_GetTokenById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createTokenData();
		
		// When
		TokenObject token = TokenDao.getInstance().get(ID);

		// Then
		assertEquals(ID, token.getObjectId());
		assertEquals(22, token.getAccountObjectId());
		assertEquals("PUBLIC_KEY", token.getPublicToken());
		assertEquals("PRIVATE_KEY", token.getPrivateToken());
		assertEquals("PLATFORM", token.getPlatformType());
		assertTrue(token.getCreateTime() > 0);
		assertTrue(token.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetOneToken_When_GetTokenByAccountWithPlatform() throws DaoCheckException, SQLException {
		// Given
		final long accountObjectId = 22;
		final String platform = "PLATFORM2";
		initialSql.createTokenData();
		
		// When
		TokenObject token = TokenDao.getInstance().getByAccountWithPlatform(accountObjectId, platform);
		
		// Then
		assertEquals(4, token.getObjectId());
		assertEquals(accountObjectId, token.getAccountObjectId());
		assertEquals(platform, token.getPlatformType());
	}
	
	@Test
	public void Should_GetOneToken_When_GetTokenByAccountObjectId() throws DaoCheckException, SQLException {
		// Given
		final long accountObjectId = 22;
		initialSql.createTokenData();
		
		// When
		List<TokenObject> tokens = TokenDao.getInstance().getByAccountId(accountObjectId);
		
		// Then
		assertEquals(2, tokens.size());
		assertEquals(2, tokens.get(0).getObjectId());
		assertEquals(accountObjectId, tokens.get(0).getAccountObjectId());
		assertEquals(4, tokens.get(1).getObjectId());
		assertEquals(accountObjectId, tokens.get(1).getAccountObjectId());
	}
	
	@Test
	public void Should_UpdateSuccess_When_UpdateFirstToken() throws SQLException, InterruptedException, DaoCheckException {
		// Given
		final long ID = 1;
		initialSql.createTokenData();
		
		final String publicToken = "new_public_token";
		final String privateToken = "new_private_token";
		
		// When
		TokenObject token = TokenDao.getInstance().get(ID);
		Thread.sleep(100);
		token.setPublicToken(publicToken);
		token.setPrivateToken(privateToken);
		token.rehash();
		boolean success = TokenDao.getInstance().update(token);
		assertTrue(success);
		
		// Then
		TokenObject tokenFromDB = TokenDao.getInstance().get(ID);
		assertEquals(token.getAccountObjectId(), tokenFromDB.getAccountObjectId());
		assertNotSame("PUBLIC_KEY", tokenFromDB.getPublicToken());
		assertNotSame("PRIVATE_KEY", tokenFromDB.getPrivateToken());
		assertEquals(tokenFromDB.getPlatformType(), tokenFromDB.getPlatformType());
		assertEquals(60, tokenFromDB.getPublicToken().length());
		assertEquals(60, tokenFromDB.getPrivateToken().length());
		assertEquals(token.getCreateTime(), tokenFromDB.getCreateTime());
		assertTrue(tokenFromDB.getUpdateTime() > token.getUpdateTime());
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneToken() throws SQLException, DaoCheckException {
		// Given
		initialSql.createTokenData();

		// When
		boolean result = TokenDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		TokenObject token = TokenDao.getInstance().get(1);
		assertNull(token);
	}
}
