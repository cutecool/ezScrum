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

public class ListProjectMembersUseCaseImpl implements ListProjectMembersUseCase {

    private final ProjectDao projectDao;
    private final AccountDao accountDao;

    public ListProjectMembersUseCaseImpl(ProjectDao projectDao, AccountDao accountDao) {
        this.projectDao = projectDao;
        this.accountDao = accountDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        output.setResult(accountDao.getProjectMembers(input.projectId()).stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> ProjectSupport.toMemberDto(accountDao, input.projectId(), acc))
                .toList());
    }
}