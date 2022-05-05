package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.appengine.repackaged.com.google.common.base.Strings;

import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.util.EncryptUtil;
import ntut.csie.ezScrum.web.dataObject.AccountObject;
import ntut.csie.ezScrum.web.dataObject.ProjectRole;
import ntut.csie.ezScrum.web.dataObject.SystemRole;
import ntut.csie.ezScrum.web.databaseEnum.AccountFieldsConsts;
import ntut.csie.ezScrum.web.databaseEnum.ProjectRoleFieldConsts;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;
import ntut.csie.ezScrum.web.databaseEnum.SystemFieldConsts;

public class AccountDao extends AbstractDAO<AccountObject, AccountObject> {

	private static Logger logger = LoggerFactory.getLogger(AccountDao.class);
	private static AccountDao sInstance = null;

	public static AccountDao getInstance() {
		if (sInstance == null) {
			sInstance = new AccountDao();
		}
		return sInstance;
	}

	@Override
	public long create(AccountObject account) {
		long createTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addInsertValue(AccountFieldsConsts.ACCOUNT, account.getUsername());
		valueSet.addInsertValue(AccountFieldsConsts.NICK_NAME, account.getNickName());
		valueSet.addInsertValue(AccountFieldsConsts.EMAIL, account.getEmail());
		valueSet.addInsertValue(AccountFieldsConsts.PASSWORD, EncryptUtil.getMd5(account.getPassword()));
		valueSet.addInsertValue(AccountFieldsConsts.ENABLE, account.getEnable());
		valueSet.addInsertValue(AccountFieldsConsts.CREATE_TIME, createTime);
		valueSet.addInsertValue(AccountFieldsConsts.UPDATE_TIME, createTime);
		
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
	public AccountObject get(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(AccountFieldsConsts.ID, id);
		String query = valueSet.getSelectQuery();
		AccountObject account = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				account = convertAccount(result);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get account data by id. ex: {}", ex.getMessage(), ex);
		}
		return account;
	}

	public AccountObject get(String username) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addTextFieldEqualCondition(AccountFieldsConsts.ACCOUNT, username);
		String query = valueSet.getSelectQuery();
		AccountObject accountObject = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				accountObject = convertAccount(result);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get account data by name. ex: {}", ex.getMessage(), ex);
		}
		return accountObject;
	}

	public List<AccountObject> getAllAccounts() {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		String query = valueSet.getSelectQuery();
		List<AccountObject> accounts = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				accounts.add(convertAccount(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get all accounts data. ex: {}", ex.getMessage(), ex);
		}
		return accounts;
	}

	@Override
	public boolean update(AccountObject account) {
		long updateTime = System.currentTimeMillis();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(AccountFieldsConsts.ID, account.getId());
		valueSet.addInsertValue(AccountFieldsConsts.NICK_NAME, account.getNickName());
		valueSet.addInsertValue(AccountFieldsConsts.EMAIL, account.getEmail());
		if (!Strings.isNullOrEmpty(account.getPassword())) {
			valueSet.addInsertValue(AccountFieldsConsts.PASSWORD, EncryptUtil.getMd5(account.getPassword()));
		}
		valueSet.addInsertValue(AccountFieldsConsts.ENABLE, account.getEnable() ? 1 : 0);
		valueSet.addInsertValue(AccountFieldsConsts.UPDATE_TIME, updateTime);
		String query = valueSet.getUpdateQuery();

		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(AccountFieldsConsts.ID, id);
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public AccountObject confirmAccount(String username, String passwordMd5) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addTextFieldEqualCondition(AccountFieldsConsts.ACCOUNT, username);
		valueSet.addTextFieldEqualCondition(AccountFieldsConsts.PASSWORD, passwordMd5);
		valueSet.addEqualCondition(AccountFieldsConsts.ENABLE, 1);
		String query = valueSet.getSelectQuery();
		AccountObject account = null;

		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next())
				account = convertAccount(result);
		} catch (SQLException ex) {
			logger.error("Failed to confirm account. ex: {}", ex.getMessage(), ex);
		}
		return account;
	}
	
	public Long createProjectRole(long projectId, long accountId, RoleEnum role) {
		long createTime = System.currentTimeMillis();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(ProjectRoleFieldConsts.PROJECT_ID, projectId);
		valueSet.addInsertValue(ProjectRoleFieldConsts.ACCOUNT_ID, accountId);
		valueSet.addInsertValue(ProjectRoleFieldConsts.ROLE, String.valueOf(role.ordinal()));
		valueSet.addInsertValue(ProjectRoleFieldConsts.CREATE_TIME, createTime);
		valueSet.addInsertValue(ProjectRoleFieldConsts.UPDATE_TIME, createTime);
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	public List<ProjectRole> getProjectRoles(long accountId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.ACCOUNT_ID, accountId);
		String query = valueSet.getSelectQuery();
		
		List<ProjectRole> roles = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				ProjectRole projectRole = new ProjectRole();
				projectRole.setId(result.getLong(ProjectRoleFieldConsts.ID));
				projectRole.setProjectId(result.getLong(ProjectRoleFieldConsts.PROJECT_ID));
				projectRole.setAccountId(result.getLong(ProjectRoleFieldConsts.ACCOUNT_ID));
				int role = result.getInt(ProjectRoleFieldConsts.ROLE);
				projectRole.setRole(RoleEnum.getRoleByIndex(role));
				projectRole.setCreateTime(result.getLong(ProjectRoleFieldConsts.CREATE_TIME));
				projectRole.setUpdateTime(result.getLong(ProjectRoleFieldConsts.UPDATE_TIME));
				roles.add(projectRole);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project role data. ex: {}", ex.getMessage(), ex);
		}
		
		return roles;
	}
	
	public boolean deleteProjectRole(long projectId, long accountId, RoleEnum role) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.PROJECT_ID, projectId);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.ACCOUNT_ID, accountId);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.ROLE, role.ordinal());
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public Long createSystemRole(long accountId, boolean isAdmin) {
		String role = isAdmin ? "admin,user" : "user";
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SystemFieldConsts.ACCOUNT_ID, accountId);
		valueSet.addInsertValue(SystemFieldConsts.ROLE, role);
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	public SystemRole getSystemRole(long accountId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SystemFieldConsts.ACCOUNT_ID, accountId);
		String query = valueSet.getSelectQuery();
		
		SystemRole role = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				role = new SystemRole();
				role.setId(result.getLong(SystemFieldConsts.ID));
				role.setAccountId(result.getLong(SystemFieldConsts.ACCOUNT_ID));
				role.setRole(result.getString(SystemFieldConsts.ROLE));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get system role data. ex: {}", ex.getMessage(), ex);
		}
		return role;
	}

	public boolean deleteSystemRole(long accountId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SystemFieldConsts.ACCOUNT_ID, accountId);
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public List<AccountObject> getProjectMembers(long id) {
		MySQLQuerySet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.PROJECT_ID, id);
		valueSet.addCrossJoinMultiCondition(AccountFieldsConsts.TABLE_NAME,
				ProjectRoleFieldConsts.ACCOUNT_ID, AccountFieldsConsts.TABLE_NAME + '.'
						+ AccountFieldsConsts.ID, AccountFieldsConsts.ENABLE, "1");
		String query = valueSet.getSelectQuery();

		List<AccountObject> members = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				AccountObject account = new AccountObject();
				account.setId(result.getLong(ProjectRoleFieldConsts.ACCOUNT_ID))
						.setUsername(result.getString(AccountFieldsConsts.ACCOUNT))
						.setNickName(result.getString(AccountFieldsConsts.NICK_NAME))
						.setPassword(result.getString(AccountFieldsConsts.PASSWORD))
						.setEmail(result.getString(AccountFieldsConsts.EMAIL))
						.setEnable(result.getBoolean(AccountFieldsConsts.ENABLE))
						.setCreateTime(result.getLong(AccountFieldsConsts.CREATE_TIME))
						.setUpdateTime(result.getLong(AccountFieldsConsts.UPDATE_TIME));
				members.add(account);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project members data. ex: {}", ex.getMessage(), ex);
		}

		return members;
	}

	public List<AccountObject> getProjectWorkers(long pid) {
		String query =
		String.format("select A.* from %s as A inner join %s as B on B.%s=%d" +
				" and B.%s=A.%s and (B.%s=%d or B.%s=%d)",
				AccountFieldsConsts.TABLE_NAME, ProjectRoleFieldConsts.TABLE_NAME, ProjectRoleFieldConsts.PROJECT_ID, pid,
				ProjectRoleFieldConsts.ACCOUNT_ID, AccountFieldsConsts.ID,
				ProjectRoleFieldConsts.ROLE, RoleEnum.ScrumMaster.ordinal(),
				ProjectRoleFieldConsts.ROLE, RoleEnum.ScrumTeam.ordinal());

		List<AccountObject> workers = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				workers.add(convertAccount(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project workers data. ex: {}", ex.getMessage(), ex);
		}
		
		return workers;
	}

	public AccountObject convertAccount(ResultSet result) throws SQLException {
		AccountObject account = new AccountObject();
		account.setId(result.getLong(AccountFieldsConsts.ID))
				.setUsername(result.getString(AccountFieldsConsts.ACCOUNT))
				.setNickName(result.getString(AccountFieldsConsts.NICK_NAME))
				.setPassword(result.getString(AccountFieldsConsts.PASSWORD))
				.setEmail(result.getString(AccountFieldsConsts.EMAIL))
				.setEnable(result.getBoolean(AccountFieldsConsts.ENABLE))
				.setCreateTime(result.getLong(AccountFieldsConsts.CREATE_TIME))
				.setUpdateTime(result.getLong(AccountFieldsConsts.UPDATE_TIME));
		return account;
	}

}
