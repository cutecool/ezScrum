package com.ezscrum.project.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListProjectWorkersUseCaseImpl implements ListProjectWorkersUseCase {

    private final ProjectGateway projectGateway;
    private final AccountGateway accountGateway;

    public ListProjectWorkersUseCaseImpl(ProjectGateway projectGateway, AccountGateway accountGateway) {
        this.projectGateway = projectGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        output.setResult(accountGateway.getProjectWorkers(input.projectId()).stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> ProjectSupport.toMemberDto(accountGateway, input.projectId(), acc))
                .toList());
    }
}