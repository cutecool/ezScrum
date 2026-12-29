package com.ezscrum.release.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.domain.model.SprintObject;

public class ListReleasesUseCaseImpl implements ListReleasesUseCase {

    private final ReleaseGateway releaseGateway;
    private final SprintGateway sprintGateway;
    private final ProjectGateway projectGateway;

    public ListReleasesUseCaseImpl(ReleaseGateway releaseGateway, SprintGateway sprintGateway, ProjectGateway projectGateway) {
        this.releaseGateway = releaseGateway;
        this.sprintGateway = sprintGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ReleaseDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<SprintObject> allSprints = sprintGateway.getSprintsByProjectId(input.projectId());
            output.setResult(releaseGateway.getReleasesByProjectId(input.projectId()).stream()
                    .sorted(Comparator.comparingLong(ReleaseObject::getReleaseId).reversed())
                    .map(r -> ReleaseSupport.toDto(r, allSprints))
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list releases: " + e.getMessage(), e);
        }
    }
}