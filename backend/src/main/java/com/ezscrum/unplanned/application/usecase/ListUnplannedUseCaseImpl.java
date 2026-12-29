package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public class ListUnplannedUseCaseImpl implements ListUnplannedUseCase {

    private final UnplannedGateway unplannedGateway;
    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public ListUnplannedUseCaseImpl(UnplannedGateway unplannedGateway, AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.unplannedGateway = unplannedGateway;
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<UnplannedDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<UnplannedObject> items = (input.sprintId() != null && input.sprintId() > 0)
                    ? unplannedGateway.getUnplannedBySprintId(input.sprintId()).stream()
                            .filter(u -> u.getProjectObjectId() == input.projectId())
                            .toList()
                    : unplannedGateway.getUnplannedsInProject(input.projectId());
            Map<Long, AccountObject> accountCache = new HashMap<>();
            output.setResult(items.stream()
                    .map(u -> UnplannedSupport.toDto(unplannedGateway, accountGateway, u, accountCache))
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list unplanned items: " + e.getMessage(), e);
        }
    }
}