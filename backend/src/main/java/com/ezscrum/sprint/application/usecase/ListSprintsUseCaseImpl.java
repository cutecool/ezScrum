package com.ezscrum.sprint.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;

public class ListSprintsUseCaseImpl implements ListSprintsUseCase {

    private final SprintGateway sprintGateway;
    private final ReleaseGateway releaseGateway;
    private final ProjectGateway projectGateway;

    public ListSprintsUseCaseImpl(SprintGateway sprintGateway, ReleaseGateway releaseGateway, ProjectGateway projectGateway) {
        this.sprintGateway = sprintGateway;
        this.releaseGateway = releaseGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<SprintDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<ReleaseObject> releases = releaseGateway.getReleasesByProjectId(input.projectId());
            output.setResult(sprintGateway.getSprintsByProjectId(input.projectId()).stream()
                    .sorted(Comparator.comparingLong(SprintObject::getSprintId).reversed()
                            .thenComparing(Comparator.comparingLong(SprintObject::getId).reversed()))
                    .map(s -> SprintSupport.toSummaryDto(s, releases, null, null, false))
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list sprints: " + e.getMessage(), e);
        }
    }
}