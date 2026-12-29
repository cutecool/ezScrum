package com.ezscrum.project.application.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListAvailableAccountsUseCaseImpl implements ListAvailableAccountsUseCase {

    private final ProjectDao projectDao;
    private final AccountDao accountDao;

    public ListAvailableAccountsUseCaseImpl(ProjectDao projectDao, AccountDao accountDao) {
        this.projectDao = projectDao;
        this.accountDao = accountDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        Set<Long> memberIds = accountDao.getProjectMembers(input.projectId()).stream()
                .map(AccountObject::getId)
                .collect(Collectors.toSet());
        output.setResult(accountDao.getAllAccounts().stream()
                .filter(AccountObject::getEnable)
                .filter(acc -> !memberIds.contains(acc.getId()))
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> new ProjectMemberDto(
                        acc.getId(),
                        acc.getUsername(),
                        acc.getNickName(),
                        acc.getDisplayName(),
                        acc.getEmail(),
                        acc.getEnable(),
                        List.of()
                ))
                .toList());
    }
}