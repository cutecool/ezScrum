package com.ezscrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.ezscrum.dao.consts.AccountFieldsConsts;
import com.ezscrum.dao.consts.ProjectRoleFieldConsts;
import com.ezscrum.dao.consts.SystemFieldConsts;
import com.ezscrum.dao.consts.TokenFieldConsts;
import com.ezscrum.dao.enums.RoleEnum;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.AccountObject;
import com.ezscrum.dao.vo.ProjectRole;
import com.ezscrum.dao.vo.SystemRole;
import com.ezscrum.util.EncryptUtil;

@Repository
public class AccountDao extends AbstractDao<AccountObject, AccountObject> {

    private static final Logger logger = LoggerFactory.getLogger(AccountDao.class);

    public AccountDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public long create(AccountObject account) {
        long createTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
        valueSet.addInsertValue(AccountFieldsConsts.ACCOUNT, account.getUsername());
        valueSet.addInsertValue(AccountFieldsConsts.NICK_NAME, account.getNickName());
        valueSet.addInsertValue(AccountFieldsConsts.EMAIL, account.getEmail());
        valueSet.addInsertValue(AccountFieldsConsts.PASSWORD, EncryptUtil.hashPassword(account.getPassword()));
        valueSet.addInsertValue(AccountFieldsConsts.ENABLE, account.getEnable());
        valueSet.addInsertValue(AccountFieldsConsts.CREATE_TIME, createTime);
        valueSet.addInsertValue(AccountFieldsConsts.UPDATE_TIME, createTime);

        return executeInsertSafe(valueSet.getPreparedInsertQuery());
    }

    @Override
    public AccountObject get(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
        valueSet.addEqualCondition(AccountFieldsConsts.ID, id);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    return convertAccount(result);
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get account data by id. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public AccountObject get(String username) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
        valueSet.addTextFieldEqualCondition(AccountFieldsConsts.ACCOUNT, username);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    return convertAccount(result);
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get account data by name. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public AccountObject getByNickName(String nickName) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
        valueSet.addTextFieldEqualCondition(AccountFieldsConsts.NICK_NAME, nickName);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    return convertAccount(result);
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get account data by nick_name. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public List<AccountObject> getAllAccounts() {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                List<AccountObject> accounts = new ArrayList<>();
                while (result.next()) {
                    accounts.add(convertAccount(result));
                }
                return accounts;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get all accounts data. ex: {}", ex.getMessage(), ex);
        }
        return new ArrayList<>();
    }

    @Override
    public boolean update(AccountObject account) {
        long updateTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
        valueSet.addEqualCondition(AccountFieldsConsts.ID, account.getId());
        valueSet.addInsertValue(AccountFieldsConsts.NICK_NAME, account.getNickName());
        valueSet.addInsertValue(AccountFieldsConsts.EMAIL, account.getEmail());
        if (account.getPassword() != null && !account.getPassword().isEmpty()) {
            valueSet.addInsertValue(AccountFieldsConsts.PASSWORD, EncryptUtil.hashPassword(account.getPassword()));
        }
        valueSet.addInsertValue(AccountFieldsConsts.ENABLE, account.getEnable() ? 1 : 0);
        valueSet.addInsertValue(AccountFieldsConsts.UPDATE_TIME, updateTime);

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    @Transactional
    public boolean delete(long id) {
        try {
            executePreparedUpdate(
                    "DELETE FROM `" + ProjectRoleFieldConsts.TABLE_NAME + "` WHERE `" + ProjectRoleFieldConsts.ACCOUNT_ID + "` = ?",
                    ps -> ps.setLong(1, id));
            executePreparedUpdate(
                    "DELETE FROM `" + SystemFieldConsts.TABLE_NAME + "` WHERE `" + SystemFieldConsts.ACCOUNT_ID + "` = ?",
                    ps -> ps.setLong(1, id));
            executePreparedUpdate(
                    "DELETE FROM `" + TokenFieldConsts.TABLE_NAME + "` WHERE `" + TokenFieldConsts.ACCOUNT_OBJECT_ID + "` = ?",
                    ps -> ps.setLong(1, id));
            return executePreparedUpdate(
                    "DELETE FROM `" + AccountFieldsConsts.TABLE_NAME + "` WHERE `" + AccountFieldsConsts.ID + "` = ?",
                    ps -> ps.setLong(1, id));
        } catch (DaoCheckException ex) {
            logger.error("Failed to delete account id={}. ex: {}", id, ex.getMessage(), ex);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }
    }

    public AccountObject confirmAccount(String username, String password) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
        valueSet.addTextFieldEqualCondition(AccountFieldsConsts.ACCOUNT, username);
        valueSet.addEqualCondition(AccountFieldsConsts.ENABLE, 1);

        try {
            AccountObject account = executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    return convertAccount(result);
                }
                return null;
            });
            if (account == null || !EncryptUtil.verifyPassword(password, account.getPassword())) {
                return null;
            }
            if (EncryptUtil.needsRehash(account.getPassword())
                    && password != null
                    && !password.equals(account.getPassword())) {
                String upgradedHash = EncryptUtil.hashPassword(password);
                String upgradeSql = "UPDATE `" + AccountFieldsConsts.TABLE_NAME + "` SET `"
                        + AccountFieldsConsts.PASSWORD + "` = ?, `" + AccountFieldsConsts.UPDATE_TIME
                        + "` = ? WHERE `" + AccountFieldsConsts.ID + "` = ?";
                try {
                    executePreparedUpdate(upgradeSql, ps -> {
                        ps.setString(1, upgradedHash);
                        ps.setLong(2, System.currentTimeMillis());
                        ps.setLong(3, account.getId());
                    });
                    account.setPassword(upgradedHash);
                } catch (DaoCheckException upgradeEx) {
                    logger.warn("Failed to upgrade password hash for user={}: {}", username, upgradeEx.getMessage());
                }
            }
            return account;
        } catch (DaoCheckException ex) {
            logger.error("Failed to confirm account. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public Long createProjectRole(long projectId, long accountId, RoleEnum role) {
        long createTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(ProjectRoleFieldConsts.PROJECT_ID, projectId);
        valueSet.addInsertValue(ProjectRoleFieldConsts.ACCOUNT_ID, accountId);
        valueSet.addInsertValue(ProjectRoleFieldConsts.ROLE, role.getIndex());
        valueSet.addInsertValue(ProjectRoleFieldConsts.CREATE_TIME, createTime);
        valueSet.addInsertValue(ProjectRoleFieldConsts.UPDATE_TIME, createTime);

        return executeInsertSafe(valueSet.getPreparedInsertQuery());
    }

    public List<ProjectRole> getProjectRoles(long accountId) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ProjectRoleFieldConsts.ACCOUNT_ID, accountId);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                List<ProjectRole> roles = new ArrayList<>();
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
                return roles;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get project role data. ex: {}", ex.getMessage(), ex);
        }
        return new ArrayList<>();
    }

    public boolean deleteProjectRole(long projectId, long accountId, RoleEnum role) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ProjectRoleFieldConsts.PROJECT_ID, projectId);
        valueSet.addEqualCondition(ProjectRoleFieldConsts.ACCOUNT_ID, accountId);
        valueSet.addEqualCondition(ProjectRoleFieldConsts.ROLE, role.getIndex());

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public Long createSystemRole(long accountId, boolean isAdmin) {
        String role = isAdmin ? "admin,user" : "user";
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(SystemFieldConsts.ACCOUNT_ID, accountId);
        valueSet.addInsertValue(SystemFieldConsts.ROLE, role);

        return executeInsertSafe(valueSet.getPreparedInsertQuery());
    }

    public SystemRole getSystemRole(long accountId) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(SystemFieldConsts.ACCOUNT_ID, accountId);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    SystemRole role = new SystemRole();
                    role.setId(result.getLong(SystemFieldConsts.ID));
                    role.setAccountId(result.getLong(SystemFieldConsts.ACCOUNT_ID));
                    role.setRole(result.getString(SystemFieldConsts.ROLE));
                    return role;
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get system role data. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public boolean deleteSystemRole(long accountId) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(SystemFieldConsts.ACCOUNT_ID, accountId);

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public List<AccountObject> getProjectMembers(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ProjectRoleFieldConsts.PROJECT_ID, id);
        valueSet.addCrossJoinMultiCondition(AccountFieldsConsts.TABLE_NAME,
                ProjectRoleFieldConsts.ACCOUNT_ID,
                AccountFieldsConsts.TABLE_NAME + '.' + AccountFieldsConsts.ID,
                AccountFieldsConsts.ENABLE, "1");

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                List<AccountObject> members = new ArrayList<>();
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
                return members;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get project members data. ex: {}", ex.getMessage(), ex);
        }

        return new ArrayList<>();
    }

    public List<AccountObject> getProjectWorkers(long pid) {
        String sql = "SELECT A.* FROM `" + AccountFieldsConsts.TABLE_NAME + "` AS A INNER JOIN `"
                + ProjectRoleFieldConsts.TABLE_NAME + "` AS B ON B.`" + ProjectRoleFieldConsts.PROJECT_ID
                + "` = ? AND B.`" + ProjectRoleFieldConsts.ACCOUNT_ID + "` = A.`" + AccountFieldsConsts.ID
                + "` AND (B.`" + ProjectRoleFieldConsts.ROLE + "` = ? OR B.`" + ProjectRoleFieldConsts.ROLE + "` = ?)";

        try {
            return executePreparedQuery(sql, ps -> {
                ps.setLong(1, pid);
                ps.setInt(2, RoleEnum.ScrumMaster.getIndex());
                ps.setInt(3, RoleEnum.ScrumTeam.getIndex());
            }, result -> {
                List<AccountObject> workers = new ArrayList<>();
                while (result.next()) {
                    workers.add(convertAccount(result));
                }
                return workers;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get project workers data. ex: {}", ex.getMessage(), ex);
        }

        return new ArrayList<>();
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
