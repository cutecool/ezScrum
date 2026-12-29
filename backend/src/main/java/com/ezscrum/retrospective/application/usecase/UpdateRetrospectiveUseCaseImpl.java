package com.ezscrum.retrospective.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveGateway;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.application.support.RetrospectiveSupport;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateRetrospectiveUseCaseImpl implements UpdateRetrospectiveUseCase {

    private final RetrospectiveGateway retrospectiveGateway;

    public UpdateRetrospectiveUseCaseImpl(RetrospectiveGateway retrospectiveGateway) {
        this.retrospectiveGateway = retrospectiveGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<RetrospectiveDto> output) throws UsecaseException {
        RetrospectiveObject existing = RetrospectiveSupport.requireRetrospective(
                retrospectiveGateway, input.projectId(), input.retroId());
        if (input.sprintId() != null) {
            existing.setSprintId(Math.max(0L, input.sprintId()));
        }
        if (input.name() != null && !input.name().isBlank()) {
            existing.setName(input.name().trim());
        }
        if (input.description() != null) {
            existing.setDescription(input.description());
        }
        if (input.type() != null && !input.type().isBlank()) {
            existing.setType(input.type().trim());
        }
        if (input.status() != null && !input.status().isBlank()) {
            existing.setStatus(input.status().trim());
        }
        retrospectiveGateway.update(existing);
        output.setResult(RetrospectiveDto.from(
                RetrospectiveSupport.requireRetrospective(retrospectiveGateway, input.projectId(), input.retroId())));
    }
}