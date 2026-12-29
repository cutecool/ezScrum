package com.ezscrum.project.application.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListAvailableAccountsUseCaseImpl implements ListAvailableAccountsUseCase {

    private final ProjectGateway projectGateway;
    private final AccountGateway accountGateway;

    public ListAvailableAccountsUseCaseImpl(ProjectGateway projectGateway, AccountGateway accountGateway) {
        this.projectGateway = projectGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        Set<Long> memberIds = accountGateway.getProjectMembers(input.projectId()).stream()
                .map(AccountObject::getId)
                .collect(Collectors.toSet());
        output.setResult(accountGateway.getAllAccounts().stream()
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