package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public class UpdateUnplannedUseCaseImpl implements UpdateUnplannedUseCase {

    private final UnplannedGateway unplannedGateway;
    private final AccountGateway accountGateway;

    public UpdateUnplannedUseCaseImpl(UnplannedGateway unplannedGateway, AccountGateway accountGateway) {
        this.unplannedGateway = unplannedGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        UnplannedObject existing = UnplannedSupport.requireUnplanned(unplannedGateway, input.projectId(), input.unplannedId());
        if (input.sprintId() != null) {
            existing.setSprintObjectId(Math.max(0L, input.sprintId()));
        }
        if (input.name() != null && !input.name().isBlank()) {
            existing.setName(input.name().trim());
        }
        if (input.handlerId() != null) {
            existing.setHandlerId(Math.max(0L, input.handlerId()));
        }
        if (input.estimation() != null) {
            existing.setEstimation(input.estimation());
        }
        if (input.actual() != null) {
            existing.setActual(input.actual());
        }
        if (input.status() != null) {
            existing.setStatus(input.status());
        }
        if (input.notes() != null) {
            existing.setNotes(input.notes());
        }
        unplannedGateway.update(existing);
        if (input.partnerIds() != null) {
            try {
                for (Long oldPid : unplannedGateway.getPartnersIdOfUnplanned(input.unplannedId())) {
                    unplannedGateway.removePartner(input.unplannedId(), oldPid);
                }
                for (Long pid : input.partnerIds()) {
                    if (pid != null && pid > 0) {
                        unplannedGateway.addPartner(input.unplannedId(), pid, input.projectId());
                    }
                }
            } catch (GatewayCheckException e) {
                throw new IllegalStateException("Failed to update unplanned partners: " + e.getMessage(), e);
            }
        }
        output.setResult(UnplannedSupport.toDto(
                unplannedGateway, accountGateway,
                UnplannedSupport.requireUnplanned(unplannedGateway, input.projectId(), input.unplannedId()),
                new HashMap<>()));
    }
}