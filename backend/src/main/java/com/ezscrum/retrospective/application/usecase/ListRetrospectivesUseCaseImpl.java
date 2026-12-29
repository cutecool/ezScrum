package com.ezscrum.retrospective.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveGateway;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;

public class ListRetrospectivesUseCaseImpl implements ListRetrospectivesUseCase {

    private final RetrospectiveGateway retrospectiveGateway;
    private final ProjectGateway projectGateway;

    public ListRetrospectivesUseCaseImpl(RetrospectiveGateway retrospectiveGateway, ProjectGateway projectGateway) {
        this.retrospectiveGateway = retrospectiveGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<RetrospectiveDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<RetrospectiveObject> list = (input.sprintId() != null && input.sprintId() > 0)
                    ? retrospectiveGateway.getRetrospectivesBySprintId(input.sprintId()).stream()
                            .filter(r -> r.getProjectId() == input.projectId())
                            .toList()
                    : retrospectiveGateway.getRetrospectivesByProjectId(input.projectId());
            output.setResult(list.stream().map(RetrospectiveDto::from).toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list retrospectives: " + e.getMessage(), e);
        }
    }
}