package com.ezscrum.account.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.account.domain.model.SystemRole;
import com.ezscrum.infrastructure.util.EncryptUtil;

class AccountGatewayTest extends BaseGatewayTest {

    @Autowired
    private AccountGateway accountGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
    }

    @Test
    void Should_CreateSuccess_When_CreateAccount() {
        final String username = "TEST_USERNAME_1";
        final String nickname = "TEST_NICKNAME_1";
        final String email = "TEST_EMAIL_1";
        final String password = "TEST_PASSWORD_1";
        final boolean enable = true;

        AccountObject account = new AccountObject();
        account.setUsername(username)
                .setNickName(nickname)
                .setEmail(email)
                .setPassword(password)
                .setEnable(enable);

        long accountId = accountGateway.create(account);

        AccountObject actualAccount = getAccountById(accountId);
        assertEquals(username, actualAccount.getUsername());
        assertEquals(nickname, actualAccount.getNickName());
        assertEquals(email, actualAccount.getEmail());
        assertTrue(EncryptUtil.verifyPassword(password, actualAccount.getPassword()));
        assertTrue(actualAccount.getEnable());
        assertTrue(actualAccount.getCreateTime() > 0);
        assertTrue(actualAccount.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneAccount_When_GetAccountById() {
        final long accountId = 2;
        createAccountData();

        AccountObject account = accountGateway.get(accountId);

        assertNotNull(account);
        assertEquals(accountId, account.getId());
        assertEquals("TEST_ACCOUNT_2", account.getUsername());
        assertEquals("ACCOUNT2", account.getNickName());
        assertEquals("TEST2@test.com", account.getEmail());
        assertEquals("123", account.getPassword());
        assertFalse(account.getEnable());
        assertTrue(account.getCreateTime() > 0);
        assertTrue(account.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneAccount_When_GetAccountByName() {
        final String accountName = "TEST_ACCOUNT_3";
        createAccountData();

        AccountObject account = accountGateway.get(accountName);

        assertNotNull(account);
        assertEquals(3, account.getId());
        assertEquals(accountName, account.getUsername());
        assertEquals("ACCOUNT3", account.getNickName());
        assertEquals("TEST3@test.com", account.getEmail());
        assertEquals("123", account.getPassword());
        assertTrue(account.getEnable());
        assertTrue(account.getCreateTime() > 0);
        assertTrue(account.getUpdateTime() > 0);
    }

    @Test
    void Should_GetThreeAccounts_When_GetAllAccounts() {
        createAccountData();

        List<AccountObject> accountList = accountGateway.getAllAccounts();

        assertEquals(3, accountList.size());
    }

    @Test
    void Should_UpdateSuccess_When_UpdateThirdAccount() throws InterruptedException {
        createAccountData();

        AccountObject account = accountGateway.get(3);
        Thread.sleep(100);
        account.setNickName("GGSOSMALL")
                .setEmail("AAA@test.com")
                .setPassword("123456")
                .setEnable(false);
        boolean updateResult = accountGateway.update(account);
        assertTrue(updateResult);

        AccountObject actualAccount = getAccountById(3);
        assertEquals(account.getId(), actualAccount.getId());
        assertEquals(account.getUsername(), actualAccount.getUsername());
        assertEquals("GGSOSMALL", actualAccount.getNickName());
        assertTrue(EncryptUtil.verifyPassword("123456", actualAccount.getPassword()));
        assertEquals("AAA@test.com", actualAccount.getEmail());
        assertFalse(actualAccount.getEnable());
        assertEquals(account.getCreateTime(), actualAccount.getCreateTime());
        assertTrue(actualAccount.getUpdateTime() > account.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneAccount() {
        createAccountData();

        boolean success = accountGateway.delete(2);

        assertTrue(success);
        AccountObject account = accountGateway.get(2);
        assertNull(account);
        List<AccountObject> accounts = accountGateway.getAllAccounts();
        assertEquals(2, accounts.size());
    }

    @Test
    void Should_GetAccount_When_ConfirmAccountWithValidInfo() {
        final String username = "TEST_ACCOUNT_1";
        final String password = "123";
        createAccountData();

        AccountObject account = accountGateway.confirmAccount(username, password);

        assertNotNull(account);
        assertEquals(username, account.getUsername());
        assertEquals(password, account.getPassword());
    }

    @Test
    void Should_NotGetAccount_When_ConfirmAccountWithInvalidInfo() {
        final String username = "TEST_ACCOUNT_2";
        final String password = "123";
        createAccountData();

        AccountObject account = accountGateway.confirmAccount(username, password);

        assertNull(account);
    }

    @Test
    void Should_CreateSuccess_When_CreateProjectRole() {
        final long projectId = 123;
        final long accountId = 2;
        final RoleEnum role = RoleEnum.ProductOwner;

        Long roleId = accountGateway.createProjectRole(projectId, accountId, role);

        assertNotNull(roleId);
        ProjectRole projectRole = getProjectRoleById(roleId);
        assertEquals(projectId, projectRole.getProjectId());
        assertEquals(accountId, projectRole.getAccountId());
        assertEquals(role, projectRole.getRole());
        assertTrue(projectRole.getCreateTime() > 0);
        assertTrue(projectRole.getUpdateTime() > 0);
    }

    @Test
    void Should_GetProjectRoles_When_GetProjectRoleByAccountId() {
        final long accountId = 2;
        createProjectRoleData();

        List<ProjectRole> projectRoles = accountGateway.getProjectRoles(accountId);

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
    void Should_DeleteRole_When_DeleteRoleBySpecificRole() {
        final long projectId = 2;
        final long accountId = 2;
        final RoleEnum role = RoleEnum.Stakeholder;
        createProjectRoleData();

        boolean success = accountGateway.deleteProjectRole(projectId, accountId, role);

        assertTrue(success);
        List<ProjectRole> projectRoles = accountGateway.getProjectRoles(accountId);
        assertEquals(1, projectRoles.size());
    }

    @Test
    void Should_CreateSuccess_When_CreateSystemRole() {
        final long accountId = 2;
        final boolean isAdmin = true;

        Long id = accountGateway.createSystemRole(accountId, isAdmin);

        assertNotNull(id);
        SystemRole systemRole = getSystemRoleById(id);
        assertEquals(accountId, systemRole.getAccountId());
        assertEquals("admin,user", systemRole.getRole());
    }

    @Test
    void Should_GetSystemRole_When_GetRoleByAccountId() {
        final long accountId = 3;
        createSystemData();

        SystemRole sysRole = accountGateway.getSystemRole(accountId);

        assertEquals(2, sysRole.getId());
        assertEquals(accountId, sysRole.getAccountId());
        assertEquals("admin,user", sysRole.getRole());
    }

    @Test
    void Should_DeleteRole_When_DeleteRoleByAccountId() {
        final long accountId = 3;
        createSystemData();

        boolean success = accountGateway.deleteSystemRole(accountId);

        assertTrue(success);
        SystemRole role = accountGateway.getSystemRole(accountId);
        assertNull(role);
    }

    @Test
    void Should_GetCorrectAccounts_WhenGetMembersOfProject() {
        final long projectId = 2;
        insertDataToDB(List.of(
                "INSERT INTO `project_role` VALUES(1, 2, 2, 3, 1650806920883, 1650806920883)",
                "INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884)",
                "INSERT INTO `project_role` VALUES(3, 3, 2, 1, 1650806920885, 1650806920885)",
                "INSERT INTO `project_role` VALUES(4, 2, 1, 1, 1650806920886, 1650806920886)",
                "INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 0, 1650806920883, 1650806920883)",
                "INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 1, 1650806920884, 1650806920884)",
                "INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885)"
        ));

        List<AccountObject> members = accountGateway.getProjectMembers(projectId);

        assertEquals(2, members.size());
        assertEquals(2, members.get(0).getId());
        assertEquals(3, members.get(1).getId());
    }

    @Test
    void Should_GetCorrectAccounts_WhenGetWorkersOfProject() {
        final long projectId = 2;
        insertDataToDB(List.of(
                "INSERT INTO `project_role` VALUES(1, 2, 1, 4, 1650806920883, 1650806920883)",
                "INSERT INTO `project_role` VALUES(2, 2, 2, 3, 1650806920884, 1650806920884)",
                "INSERT INTO `project_role` VALUES(3, 2, 3, 2, 1650806920885, 1650806920885)",
                "INSERT INTO `project_role` VALUES(4, 3, 4, 3, 1650806920886, 1650806920886)",
                "INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 0, 1650806920883, 1650806920883)",
                "INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 1, 1650806920884, 1650806920884)",
                "INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885)",
                "INSERT INTO `account` VALUES(4, 'TEST_ACCOUNT_4', 'ACCOUNT4', 'TEST4@test.com', '123', 1, 1650806920886, 1650806920886)"
        ));

        List<AccountObject> members = accountGateway.getProjectWorkers(projectId);

        assertEquals(2, members.size());
        assertEquals(2, members.get(0).getId());
        assertEquals(3, members.get(1).getId());
    }
}
