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
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public class AddProjectMemberUseCaseImpl implements AddProjectMemberUseCase {

    private final ProjectGateway projectGateway;
    private final AccountGateway accountGateway;

    public AddProjectMemberUseCaseImpl(ProjectGateway projectGateway, AccountGateway accountGateway) {
        this.projectGateway = projectGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        if (accountGateway.get(input.accountId()) == null) {
            throw new ResourceNotFoundException("Account not found: " + input.accountId());
        }
        boolean alreadyHas = accountGateway.getProjectRoles(input.accountId()).stream()
                .anyMatch(r -> r.getProjectId() == input.projectId() && r.getRole() == input.role());
        if (!alreadyHas) {
            accountGateway.createProjectRole(input.projectId(), input.accountId(), input.role());
        }
        output.setResult(accountGateway.getProjectMembers(input.projectId()).stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> ProjectSupport.toMemberDto(accountGateway, input.projectId(), acc))
                .toList());
    }
}