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
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;

public class MoveSprintUseCaseImpl implements MoveSprintUseCase {

    private final SprintGateway sprintGateway;
    private final ReleaseGateway releaseGateway;
    private final ProjectGateway projectGateway;

    public MoveSprintUseCaseImpl(SprintGateway sprintGateway, ReleaseGateway releaseGateway, ProjectGateway projectGateway) {
        this.sprintGateway = sprintGateway;
        this.releaseGateway = releaseGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<List<SprintDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            if (input.oldSprintId() != input.newSprintId()) {
                List<SprintObject> sprints = sprintGateway.getSprintsByProjectId(input.projectId()).stream()
                        .sorted(Comparator.comparingLong(SprintObject::getSprintId))
                        .toList();
                SprintObject moving = sprints.stream()
                        .filter(s -> s.getSprintId() == input.oldSprintId())
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Sprint number not found: " + input.oldSprintId()));
                boolean targetExists = sprints.stream().anyMatch(s -> s.getSprintId() == input.newSprintId());
                if (!targetExists) {
                    throw new ResourceNotFoundException("Target sprint number not found: " + input.newSprintId());
                }

                if (input.oldSprintId() < input.newSprintId()) {
                    for (SprintObject s : sprints) {
                        if (s.getSprintId() > input.oldSprintId() && s.getSprintId() <= input.newSprintId()) {
                            sprintGateway.updateSprintId(s.getId(), s.getSprintId() - 1);
                        }
                    }
                } else {
                    for (SprintObject s : sprints) {
                        if (s.getSprintId() >= input.newSprintId() && s.getSprintId() < input.oldSprintId()) {
                            sprintGateway.updateSprintId(s.getId(), s.getSprintId() + 1);
                        }
                    }
                }
                sprintGateway.updateSprintId(moving.getId(), input.newSprintId());
            }
            List<ReleaseObject> releases = releaseGateway.getReleasesByProjectId(input.projectId());
            output.setResult(sprintGateway.getSprintsByProjectId(input.projectId()).stream()
                    .sorted(Comparator.comparingLong(SprintObject::getSprintId).reversed()
                            .thenComparing(Comparator.comparingLong(SprintObject::getId).reversed()))
                    .map(s -> SprintSupport.toSummaryDto(s, releases, null, null, false))
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to move sprint: " + e.getMessage(), e);
        }
    }
}