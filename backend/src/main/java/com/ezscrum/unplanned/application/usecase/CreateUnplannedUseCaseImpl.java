package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public class CreateUnplannedUseCaseImpl implements CreateUnplannedUseCase {

    private final UnplannedGateway unplannedGateway;
    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public CreateUnplannedUseCaseImpl(UnplannedGateway unplannedGateway, AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.unplannedGateway = unplannedGateway;
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        UnplannedObject obj = new UnplannedObject()
                .setProjectObjectId(input.projectId())
                .setSprintObjectId(Math.max(0L, input.sprintId()))
                .setName(input.name().trim())
                .setHandlerId(input.handlerId() != null && input.handlerId() > 0 ? input.handlerId() : 0L)
                .setEstimation(input.estimation() != null ? input.estimation() : 0)
                .setActual(input.actual() != null ? input.actual() : 0)
                .setStatus(input.status() != null ? input.status() : UnplannedStatus.NEW)
                .setNotes(input.notes() != null ? input.notes() : "");
        try {
            long id = unplannedGateway.create(obj);
            if (input.partnerIds() != null) {
                for (Long pid : input.partnerIds()) {
                    if (pid != null && pid > 0) {
                        unplannedGateway.addPartner(id, pid, input.projectId());
                    }
                }
            }
            output.setResult(UnplannedSupport.toDto(
                    unplannedGateway, accountGateway,
                    UnplannedSupport.requireUnplanned(unplannedGateway, input.projectId(), id),
                    new HashMap<>()));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create unplanned item: " + e.getMessage(), e);
        }
    }
}