package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.util.EncryptUtil;
import ntut.csie.ezScrum.web.dataObject.AccountObject;
import ntut.csie.ezScrum.web.dataObject.ProjectRole;
import ntut.csie.ezScrum.web.dataObject.SystemRole;
import ntut.csie.ezScrum.web.databaseEnum.AccountFieldsConsts;
import ntut.csie.ezScrum.web.databaseEnum.ProjectRoleFieldConsts;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;
import ntut.csie.ezScrum.web.databaseEnum.SystemFieldConsts;

public class AccountDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(AccountDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	private static Configuration mConfig;
	private static InitialSQL initialSql;

	@BeforeClass
	public static void beforeClass() {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.setDBName("unit_test");
		mConfig.save();
		
		initialSql = new InitialSQL(mConfig);
		initialSql.exe();
	}
	
	@AfterClass
	public static void afterClass() {
		if (mConfig != null) {
			mConfig.setTestMode(false);
			mConfig.setDBName("test");
			mConfig.save();
		}
	}

	@Before
	public void setUp() throws SQLException {
		logger.debug(">>>>>>>>>>>>>> test: {}", testname.getMethodName());
		initialSql.clearAccountData();
	}

	@Test
	public void Should_CreateSuccess_When_CreateAccount() {
		// Given
		final String username = "TEST_USERNAME_1";
		final String nickname =  "TEST_NICKNAME_1";
		final String email = "TEST_EMAIL_1";
		final String password = "TEST_PASSWORD_1";
		final boolean enable = true;
		
		AccountObject account = new AccountObject();
		account.setUsername(username)
				.setNickName(nickname)
				.setEmail(email)
				.setPassword(password)
				.setEnable(enable);
		
		// When
		long accountId = AccountDao.getInstance().create(account);
		
		// Then
		AccountObject actualAccount = getAccountById(accountId);
		assertEquals(username, actualAccount.getUsername());
		assertEquals(nickname, actualAccount.getNickName());
		assertEquals(email, actualAccount.getEmail());
		assertEquals(EncryptUtil.getMd5(password), actualAccount.getPassword());
		assertTrue(actualAccount.getEnable());
		assertTrue(actualAccount.getCreateTime() > 0);
		assertTrue(actualAccount.getUpdateTime() > 0);
	}
	
	private AccountObject getAccountById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(AccountFieldsConsts.ID, id);
		String query = valueSet.getSelectQuery();
		
		AccountObject account = new AccountObject();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				account.setId(result.getLong(AccountFieldsConsts.ID))
						.setUsername(result.getString(AccountFieldsConsts.ACCOUNT))
						.setNickName(result.getString(AccountFieldsConsts.NICK_NAME))
						.setEmail(result.getString(AccountFieldsConsts.EMAIL))
						.setPassword(result.getString(AccountFieldsConsts.PASSWORD))
						.setEnable(result.getBoolean(AccountFieldsConsts.ENABLE))
						.setCreateTime(result.getLong(AccountFieldsConsts.CREATE_TIME))
						.setUpdateTime(result.getLong(AccountFieldsConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get account data. ex: {}", ex.getMessage(), ex);
		}
		
		return account;
	}
	
	@Test
	public void Should_GetOneAccount_When_GetAccountById() throws SQLException {
		// Given
		final long ACCOUNT_ID = 2;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		AccountObject account = AccountDao.getInstance().get(ACCOUNT_ID);
		
		// Then
		assertNotNull(account);
		assertEquals(ACCOUNT_ID, account.getId());
		assertEquals("TEST_ACCOUNT_2", account.getUsername());
		assertEquals("ACCOUNT2", account.getNickName());
		assertEquals("TEST2@test.com", account.getEmail());
		assertEquals("123", account.getPassword());
		assertFalse(account.getEnable());
		assertTrue(account.getCreateTime() > 0);
		assertTrue(account.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetOneAccount_When_GetAccountByName() throws SQLException {
		// Given
		final String ACCOUNT_NAME = "TEST_ACCOUNT_3";
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		AccountObject account = AccountDao.getInstance().get(ACCOUNT_NAME);
		
		// Then
		assertNotNull(account);
		assertEquals(3, account.getId());
		assertEquals(ACCOUNT_NAME, account.getUsername());
		assertEquals("ACCOUNT3", account.getNickName());
		assertEquals("TEST3@test.com", account.getEmail());
		assertEquals("123", account.getPassword());
		assertTrue(account.getEnable());
		assertTrue(account.getCreateTime() > 0);
		assertTrue(account.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetThreeAccounts_When_GetAllAccounts() throws SQLException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		List<AccountObject> accountList = AccountDao.getInstance().getAllAccounts();
		
		// Then
		assertEquals(3, accountList.size());
	}
	
	@Test
	public void Should_UpdateSuccess_When_UpdateThirdAccount() throws SQLException, InterruptedException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		AccountObject account = AccountDao.getInstance().get(3);
		Thread.sleep(100);
		account.setNickName("GGSOSMALL")
				.setEmail("AAA@test.com")
				.setPassword("123456")
				.setEnable(false);
		boolean updateResult = AccountDao.getInstance().update(account);
		assertTrue(updateResult);
		
		// Then
		AccountObject actualAccount = getAccountById(3);
		assertEquals(account.getId(), actualAccount.getId());
		assertEquals(account.getUsername(), actualAccount.getUsername());
		assertEquals("GGSOSMALL", actualAccount.getNickName());
		assertEquals(EncryptUtil.getMd5("123456"), actualAccount.getPassword());
		assertEquals("AAA@test.com", actualAccount.getEmail());
		assertFalse(actualAccount.getEnable());
		assertEquals(account.getCreateTime(), actualAccount.getCreateTime());
		assertTrue(actualAccount.getUpdateTime() > account.getUpdateTime());
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneAccount() throws SQLException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		boolean success = AccountDao.getInstance().delete(2);
		
		// Then
		assertTrue(success);
		AccountObject account = AccountDao.getInstance().get(2);
		assertNull(account);
		List<AccountObject> accounts = AccountDao.getInstance().getAllAccounts();
		assertEquals(2, accounts.size());
	}
	
	@Test
	public void Should_GetAccount_When_ConfirmAccountWithValidInfo() throws SQLException {
		// Given
		final String USERNAME = "TEST_ACCOUNT_2";
		final String PASSWORD = "123";
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 0, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 1, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 0, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		AccountObject account = AccountDao.getInstance().confirmAccount(USERNAME, PASSWORD);
		
		// Then
		assertNotNull(account);
		assertEquals(USERNAME, account.getUsername());
		assertEquals(PASSWORD, account.getPassword());
	}
	
	@Test
	public void Should_NotGetAccount_When_ConfirmAccountWithInvalidInfo() throws SQLException {
		// Given
		final String USERNAME = "TEST_ACCOUNT_1";
		final String PASSWORD = "123";
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 0, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 1, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 0, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		AccountObject account = AccountDao.getInstance().confirmAccount(USERNAME, PASSWORD);
		
		// Then
		assertNull(account);
	}
	
	@Test
	public void Should_CreateSuccess_When_CreateProjectRole() {
		// Given
		final long PROJECT_ID = 123;
		final long ACCOUNT_ID =  2;
		final RoleEnum ROLE = RoleEnum.ProductOwner;
		
		// When
		Long roleId = AccountDao.getInstance().createProjectRole(PROJECT_ID, ACCOUNT_ID, ROLE);
		
		// Then
		assertNotNull(roleId);
		ProjectRole projectRole = getProjectRoleById(roleId);
		assertEquals(PROJECT_ID, projectRole.getProjectId());
		assertEquals(ACCOUNT_ID, projectRole.getAccountId());
		assertEquals(ROLE, projectRole.getRole());
		assertTrue(projectRole.getCreateTime() > 0);
		assertTrue(projectRole.getUpdateTime() > 0);
	}
	
	private ProjectRole getProjectRoleById(long roleId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.ID, roleId);
		String query = valueSet.getSelectQuery();
		
		ProjectRole projectRole = new ProjectRole();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				projectRole.setId(result.getLong(ProjectRoleFieldConsts.ID));
				projectRole.setProjectId(result.getLong(ProjectRoleFieldConsts.PROJECT_ID));
				projectRole.setAccountId(result.getLong(ProjectRoleFieldConsts.ACCOUNT_ID));
				int role = result.getInt(ProjectRoleFieldConsts.ROLE);
				projectRole.setRole(RoleEnum.getRoleByIndex(role));
				projectRole.setCreateTime(result.getLong(ProjectRoleFieldConsts.CREATE_TIME));
				projectRole.setUpdateTime(result.getLong(ProjectRoleFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project role data. ex: {}", ex.getMessage(), ex);
		}
		
		return projectRole;
	}
	
	@Test
	public void Should_GetProjectRoles_When_GetProjectRoleByAccountId() throws SQLException {
		// Given
		final long accountId = 2;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project_role` VALUES(1, 2, 2, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884);",
				"INSERT INTO `project_role` VALUES(3, 3, 2, 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		List<ProjectRole> projectRoles = AccountDao.getInstance().getProjectRoles(accountId);
		
		// Then
		assertEquals(2, projectRoles.size());
		
		ProjectRole role = projectRoles.get(0);
		assertEquals(1, role.getId());
		assertEquals(2, role.getProjectId());
		assertEquals(accountId, role.getAccountId());
		assertEquals(RoleEnum.Stakeholder, role.getRole());
		assertTrue(role.getCreateTime() > 0);
		assertTrue(role.getUpdateTime() > 0);
		
		 role = projectRoles.get(1);
		assertEquals(3, role.getId());
		assertEquals(3, role.getProjectId());
		assertEquals(accountId, role.getAccountId());
		assertEquals(RoleEnum.ScrumMaster, role.getRole());
		assertTrue(role.getCreateTime() > 0);
		assertTrue(role.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_DeleteRole_When_DeleteRoleBySpecificRole() throws SQLException {
		// Given
		final long projectId = 2;
		final long accountId = 2;
		final RoleEnum role = RoleEnum.Stakeholder;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project_role` VALUES(1, 2, 2, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884);",
				"INSERT INTO `project_role` VALUES(3, 3, 2, 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		boolean success = AccountDao.getInstance().deleteProjectRole(projectId, accountId, role);
		
		// Then
		assertTrue(success);
		List<ProjectRole> projectRoles = AccountDao.getInstance().getProjectRoles(accountId);
		assertEquals(1, projectRoles.size());
	}
	
	@Test
	public void Should_CreateSuccess_When_CreateSystemRole() {
		// Given
		final long accountId = 2;
		final boolean isAdmin = true;
		
		// When
		Long id = AccountDao.getInstance().createSystemRole(accountId, isAdmin);
		
		// Then
		assertNotNull(id);
		SystemRole projectRole = getSystemRoleById(id);
		assertEquals(accountId, projectRole.getAccountId());
		assertEquals("admin,user", projectRole.getRole());
	}
	
	private SystemRole getSystemRoleById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SystemFieldConsts.ID, id);
		String query = valueSet.getSelectQuery();
		
		SystemRole role = new SystemRole();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				role.setId(result.getLong(SystemFieldConsts.ID));
				role.setAccountId(result.getLong(SystemFieldConsts.ACCOUNT_ID));
				role.setRole(result.getString(SystemFieldConsts.ROLE));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get system role data. ex: {}", ex.getMessage(), ex);
		}
		
		return role;
	}
	
	@Test
	public void Should_GetSystemRole_When_GetRoleByAccountId() throws SQLException {
		// Given
		final long accountId = 3;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `system` VALUES(1, 2, 'user');",
				"INSERT INTO `system` VALUES(2, 3, 'admin,user');",
				"INSERT INTO `system` VALUES(3, 4, 'user');");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		SystemRole sysRole = AccountDao.getInstance().getSystemRole(accountId);
		
		// Then
		assertEquals(2, sysRole.getId());
		assertEquals(accountId, sysRole.getAccountId());
		assertEquals("admin,user", sysRole.getRole());
	}
	
	@Test
	public void Should_DeleteRole_When_DeleteRoleByAccountId() throws SQLException {
		// Given
		final long accountId = 3;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `system` VALUES(1, 2, 'user');",
				"INSERT INTO `system` VALUES(2, 3, 'admin,user');",
				"INSERT INTO `system` VALUES(3, 4, 'user');");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		boolean success = AccountDao.getInstance().deleteSystemRole(accountId);
		
		// Then
		assertTrue(success);
		SystemRole role = AccountDao.getInstance().getSystemRole(accountId);
		assertNull(role);
	}
	
	@Test
	public void Should_GetCorrectAccounts_WhenGetMembersOfProject() throws SQLException {
		// Given
		final long projectId = 2;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project_role` VALUES(1, 2, 2, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884);",
				"INSERT INTO `project_role` VALUES(3, 3, 2, 1, 1650806920885, 1650806920885);",
				"INSERT INTO `project_role` VALUES(4, 2, 1, 1, 1650806920886, 1650806920886);",
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 0, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 1, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		List<AccountObject> members = AccountDao.getInstance().getProjectMembers(projectId);
		
		// Then
		assertEquals(2, members.size());
		assertEquals(2, members.get(0).getId());
		assertEquals(3, members.get(1).getId());
	}
	
	@Test
	public void Should_GetCorrectAccounts_WhenGetWorkersOfProject() throws SQLException {
		// Given
		final long projectId = 2;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project_role` VALUES(1, 2, 1, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `project_role` VALUES(2, 2, 2, 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project_role` VALUES(3, 2, 3, 1, 1650806920885, 1650806920885);",
				"INSERT INTO `project_role` VALUES(4, 3, 4, 2, 1650806920886, 1650806920886);",
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 0, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 1, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);",
				"INSERT INTO `account` VALUES(4, 'TEST_ACCOUNT_4', 'ACCOUNT4', 'TEST4@test.com', '123', 1, 1650806920886, 1650806920886);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		List<AccountObject> members = AccountDao.getInstance().getProjectWorkers(projectId);
		
		// Then
		assertEquals(2, members.size());
		assertEquals(2, members.get(0).getId());
		assertEquals(3, members.get(1).getId());
	}
}
