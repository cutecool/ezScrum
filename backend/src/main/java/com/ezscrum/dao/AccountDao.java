package com.ezscrum.dao;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.enums.RoleEnum;
import com.ezscrum.dao.vo.AccountObject;
import com.ezscrum.dao.vo.ProjectRole;
import com.ezscrum.dao.vo.SystemRole;
import com.ezscrum.persistence.entity.AccountEntity;
import com.ezscrum.persistence.entity.ProjectRoleEntity;
import com.ezscrum.persistence.entity.SystemRoleEntity;
import com.ezscrum.persistence.repository.AccountJpaRepository;
import com.ezscrum.persistence.repository.ProjectRoleJpaRepository;
import com.ezscrum.persistence.repository.SystemRoleJpaRepository;
import com.ezscrum.persistence.repository.TokenJpaRepository;
import com.ezscrum.util.EncryptUtil;

@Repository
public class AccountDao {

    private static final Logger logger = LoggerFactory.getLogger(AccountDao.class);

    private final AccountJpaRepository accountJpaRepository;
    private final ProjectRoleJpaRepository projectRoleJpaRepository;
    private final SystemRoleJpaRepository systemRoleJpaRepository;
    private final TokenJpaRepository tokenJpaRepository;

    public AccountDao(AccountJpaRepository accountJpaRepository,
                      ProjectRoleJpaRepository projectRoleJpaRepository,
                      SystemRoleJpaRepository systemRoleJpaRepository,
                      TokenJpaRepository tokenJpaRepository) {
        this.accountJpaRepository = accountJpaRepository;
        this.projectRoleJpaRepository = projectRoleJpaRepository;
        this.systemRoleJpaRepository = systemRoleJpaRepository;
        this.tokenJpaRepository = tokenJpaRepository;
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
        return accountJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public AccountObject get(long id) {
        return accountJpaRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public AccountObject get(String username) {
        return accountJpaRepository.findByAccount(username)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public AccountObject getByNickName(String nickName) {
        return accountJpaRepository.findByNickName(nickName)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<AccountObject> getAllAccounts() {
        return accountJpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional
    public boolean update(AccountObject account) {
        Optional<AccountEntity> opt = accountJpaRepository.findById(account.getId());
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
        accountJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        projectRoleJpaRepository.deleteByAccountId(id);
        systemRoleJpaRepository.deleteByAccountId(id);
        tokenJpaRepository.deleteByAccountObjectId(id);
        if (!accountJpaRepository.existsById(id)) {
            return false;
        }
        accountJpaRepository.deleteById(id);
        accountJpaRepository.flush();
        return true;
    }

    @Transactional
    public AccountObject confirmAccount(String username, String password) {
        Optional<AccountEntity> opt = accountJpaRepository.findByAccountAndEnableTrue(username);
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
                accountJpaRepository.saveAndFlush(entity);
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
        return projectRoleJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public List<ProjectRole> getProjectRoles(long accountId) {
        return projectRoleJpaRepository.findByAccountIdOrderByIdAsc(accountId).stream()
                .map(this::toProjectRoleDomain)
                .toList();
    }

    @Transactional
    public boolean deleteProjectRole(long projectId, long accountId, RoleEnum role) {
        return projectRoleJpaRepository.deleteByProjectIdAndAccountIdAndRole(projectId, accountId, role.getIndex()) > 0;
    }

    @Transactional
    public Long createSystemRole(long accountId, boolean isAdmin) {
        SystemRoleEntity entity = new SystemRoleEntity();
        entity.setAccountId(accountId);
        entity.setRole(isAdmin ? "admin,user" : "user");
        return systemRoleJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public SystemRole getSystemRole(long accountId) {
        return systemRoleJpaRepository.findByAccountId(accountId)
                .map(this::toSystemRoleDomain)
                .orElse(null);
    }

    @Transactional
    public boolean deleteSystemRole(long accountId) {
        return systemRoleJpaRepository.deleteByAccountId(accountId) > 0;
    }

    @Transactional(readOnly = true)
    public List<AccountObject> getProjectMembers(long projectId) {
        return accountJpaRepository.findEnabledProjectMembers(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AccountObject> getProjectWorkers(long projectId) {
        List<Integer> workerRoles = List.of(RoleEnum.ScrumMaster.getIndex(), RoleEnum.ScrumTeam.getIndex());
        return accountJpaRepository.findProjectWorkers(projectId, workerRoles).stream()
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
