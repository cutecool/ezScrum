package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class AssignAccountProjectRoleUseCaseImpl implements AssignAccountProjectRoleUseCase {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public AssignAccountProjectRoleUseCaseImpl(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountSupport.requireAccount(accountDao, input.accountId());
        ProjectSupport.requireProject(projectDao, input.projectId());
        boolean alreadyHas = accountDao.getProjectRoles(input.accountId()).stream()
                .anyMatch(r -> r.getProjectId() == input.projectId() && r.getRole() == input.role());
        if (!alreadyHas) {
            accountDao.createProjectRole(input.projectId(), input.accountId(), input.role());
        }
        output.setResult(AccountSupport.toDto(accountDao, projectDao, AccountSupport.requireAccount(accountDao, input.accountId())));
    }
}