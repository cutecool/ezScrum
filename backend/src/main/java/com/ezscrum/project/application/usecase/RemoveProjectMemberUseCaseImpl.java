package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class RemoveProjectMemberUseCaseImpl implements RemoveProjectMemberUseCase {

    private final ProjectDao projectDao;
    private final AccountDao accountDao;

    public RemoveProjectMemberUseCaseImpl(ProjectDao projectDao, AccountDao accountDao) {
        this.projectDao = projectDao;
        this.accountDao = accountDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        accountDao.deleteProjectRole(input.projectId(), input.accountId(), input.role());
    }
}