package com.ezscrum.project.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public class AddProjectMemberUseCaseImpl implements AddProjectMemberUseCase {

    private final ProjectDao projectDao;
    private final AccountDao accountDao;

    public AddProjectMemberUseCaseImpl(ProjectDao projectDao, AccountDao accountDao) {
        this.projectDao = projectDao;
        this.accountDao = accountDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        if (accountDao.get(input.accountId()) == null) {
            throw new ResourceNotFoundException("Account not found: " + input.accountId());
        }
        boolean alreadyHas = accountDao.getProjectRoles(input.accountId()).stream()
                .anyMatch(r -> r.getProjectId() == input.projectId() && r.getRole() == input.role());
        if (!alreadyHas) {
            accountDao.createProjectRole(input.projectId(), input.accountId(), input.role());
        }
        output.setResult(accountDao.getProjectMembers(input.projectId()).stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> ProjectSupport.toMemberDto(accountDao, input.projectId(), acc))
                .toList());
    }
}