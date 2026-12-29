package com.ezscrum.retrospective.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveGateway;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.application.support.RetrospectiveSupport;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;

public class CreateRetrospectiveUseCaseImpl implements CreateRetrospectiveUseCase {

    private final RetrospectiveGateway retrospectiveGateway;
    private final ProjectGateway projectGateway;

    public CreateRetrospectiveUseCaseImpl(RetrospectiveGateway retrospectiveGateway, ProjectGateway projectGateway) {
        this.retrospectiveGateway = retrospectiveGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<RetrospectiveDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        RetrospectiveObject obj = new RetrospectiveObject()
                .setProjectId(input.projectId())
                .setSprintId(Math.max(0L, input.sprintId()))
                .setName(input.name().trim())
                .setDescription(input.description() != null ? input.description() : "")
                .setType(input.type() != null && !input.type().isBlank() ? input.type().trim() : "Good")
                .setStatus(input.status() != null && !input.status().isBlank() ? input.status().trim() : "new");
        try {
            long id = retrospectiveGateway.create(obj);
            output.setResult(RetrospectiveDto.from(
                    RetrospectiveSupport.requireRetrospective(retrospectiveGateway, input.projectId(), id)));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create retrospective: " + e.getMessage(), e);
        }
    }
}