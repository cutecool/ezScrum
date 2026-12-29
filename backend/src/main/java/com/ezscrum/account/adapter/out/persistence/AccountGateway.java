package com.ezscrum.account.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.account.domain.model.SystemRole;
import com.ezscrum.account.adapter.out.persistence.entity.AccountEntity;
import com.ezscrum.account.adapter.out.persistence.entity.ProjectRoleEntity;
import com.ezscrum.account.adapter.out.persistence.entity.SystemRoleEntity;
import com.ezscrum.account.adapter.out.persistence.repository.AccountPoRepository;
import com.ezscrum.account.adapter.out.persistence.repository.ProjectRolePoRepository;
import com.ezscrum.account.adapter.out.persistence.repository.SystemRolePoRepository;
import com.ezscrum.account.adapter.out.persistence.repository.TokenPoRepository;
import com.ezscrum.infrastructure.util.EncryptUtil;

@Repository
public class AccountGateway {

    private static final Logger logger = LoggerFactory.getLogger(AccountGateway.class);

    private final AccountPoRepository accountPoRepository;
    private final ProjectRolePoRepository projectRolePoRepository;
    private final SystemRolePoRepository systemRolePoRepository;
    private final TokenPoRepository tokenPoRepository;

    public AccountGateway(AccountPoRepository accountPoRepository,
                      ProjectRolePoRepository projectRolePoRepository,
                      SystemRolePoRepository systemRolePoRepository,
                      TokenPoRepository tokenPoRepository) {
        this.accountPoRepository = accountPoRepository;
        this.projectRolePoRepository = projectRolePoRepository;
        this.systemRolePoRepository = systemRolePoRepository;
        this.tokenPoRepository = tokenPoRepository;
    }

    @Transactional
    public long create(AccountObject account) {
        long createTime = System.currentTimeMillis();
        AccountEntity entity = new AccountEntity();
        entity.setAccount(account.getUsername());
        entity.setNickName(account.getNickName());
        entity.setEmail(account.getEmail());
        entity.setPassword(EncryptUtil.hashPassword(account.getPassword()));
        entity.setEnable(account.getEnable());
        entity.setCreateTime(createTime);
        entity.setUpdateTime(createTime);
        return accountPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public AccountObject get(long id) {
        return accountPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public AccountObject get(String username) {
        return accountPoRepository.findByAccount(username)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public AccountObject getByNickName(String nickName) {
        return accountPoRepository.findByNickName(nickName)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AccountObject> getAllAccounts() {
        return accountPoRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional
    public boolean update(AccountObject account) {
        Optional<AccountEntity> opt = accountPoRepository.findById(account.getId());
        if (opt.isEmpty()) {
            return false;
        }
        AccountEntity entity = opt.get();
        entity.setNickName(account.getNickName());
        entity.setEmail(account.getEmail());
        if (account.getPassword() != null && !account.getPassword().isEmpty()) {
            entity.setPassword(EncryptUtil.hashPassword(account.getPassword()));
        }
        entity.setEnable(account.getEnable());
        entity.setUpdateTime(System.currentTimeMillis());
        accountPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        projectRolePoRepository.deleteByAccountId(id);
        systemRolePoRepository.deleteByAccountId(id);
        tokenPoRepository.deleteByAccountObjectId(id);
        if (!accountPoRepository.existsById(id)) {
            return false;
        }
        accountPoRepository.deleteById(id);
        accountPoRepository.flush();
        return true;
    }

    @Transactional
    public AccountObject confirmAccount(String username, String password) {
        Optional<AccountEntity> opt = accountPoRepository.findByAccountAndEnableTrue(username);
        if (opt.isEmpty()) {
            return null;
        }
        AccountEntity entity = opt.get();
        if (!EncryptUtil.verifyPassword(password, entity.getPassword())) {
            return null;
        }
        if (EncryptUtil.needsRehash(entity.getPassword())
                && password != null
                && !password.equals(entity.getPassword())) {
            try {
                String upgradedHash = EncryptUtil.hashPassword(password);
                entity.setPassword(upgradedHash);
                entity.setUpdateTime(System.currentTimeMillis());
                accountPoRepository.saveAndFlush(entity);
            } catch (RuntimeException upgradeEx) {
                logger.warn("Failed to upgrade password hash for user={}: {}", username, upgradeEx.getMessage());
            }
        }
        return toDomain(entity);
    }

    @Transactional
    public Long createProjectRole(long projectId, long accountId, RoleEnum role) {
        long createTime = System.currentTimeMillis();
        ProjectRoleEntity entity = new ProjectRoleEntity();
        entity.setProjectId(projectId);
        entity.setAccountId(accountId);
        entity.setRole(role.getIndex());
        entity.setCreateTime(createTime);
        entity.setUpdateTime(createTime);
        return projectRolePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public List<ProjectRole> getProjectRoles(long accountId) {
        return projectRolePoRepository.findByAccountIdOrderByIdAsc(accountId).stream()
                .map(this::toProjectRoleDomain)
                .toList();
    }

    @Transactional
    public boolean deleteProjectRole(long projectId, long accountId, RoleEnum role) {
        return projectRolePoRepository.deleteByProjectIdAndAccountIdAndRole(projectId, accountId, role.getIndex()) > 0;
    }

    @Transactional
    public Long createSystemRole(long accountId, boolean isAdmin) {
        SystemRoleEntity entity = new SystemRoleEntity();
        entity.setAccountId(accountId);
        entity.setRole(isAdmin ? "admin,user" : "user");
        return systemRolePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public SystemRole getSystemRole(long accountId) {
        return systemRolePoRepository.findByAccountId(accountId)
                .map(this::toSystemRoleDomain)
                .orElse(null);
    }

    @Transactional
    public boolean deleteSystemRole(long accountId) {
        return systemRolePoRepository.deleteByAccountId(accountId) > 0;
    }

    @Transactional(readOnly = true)
    public List<AccountObject> getProjectMembers(long projectId) {
        return accountPoRepository.findEnabledProjectMembers(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AccountObject> getProjectWorkers(long projectId) {
        List<Integer> workerRoles = List.of(RoleEnum.ScrumMaster.getIndex(), RoleEnum.ScrumTeam.getIndex());
        return accountPoRepository.findProjectWorkers(projectId, workerRoles).stream()
                .map(this::toDomain)
                .toList();
    }

    private AccountObject toDomain(AccountEntity entity) {
        return new AccountObject()
                .setId(entity.getId())
                .setUsername(entity.getAccount())
                .setNickName(entity.getNickName())
                .setPassword(entity.getPassword())
                .setEmail(entity.getEmail())
                .setEnable(entity.isEnable())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }

    private ProjectRole toProjectRoleDomain(ProjectRoleEntity entity) {
        ProjectRole role = new ProjectRole();
        role.setId(entity.getId());
        role.setProjectId(entity.getProjectId());
        role.setAccountId(entity.getAccountId());
        role.setRole(RoleEnum.getRoleByIndex(entity.getRole()));
        role.setCreateTime(entity.getCreateTime());
        role.setUpdateTime(entity.getUpdateTime());
        return role;
    }

    private SystemRole toSystemRoleDomain(SystemRoleEntity entity) {
        SystemRole role = new SystemRole();
        role.setId(entity.getId());
        role.setAccountId(entity.getAccountId());
        role.setRole(entity.getRole());
        return role;
    }
}
