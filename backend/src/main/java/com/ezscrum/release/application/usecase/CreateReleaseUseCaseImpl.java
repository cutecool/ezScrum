package com.ezscrum.release.application.usecase;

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

public class CreateReleaseUseCaseImpl implements CreateReleaseUseCase {

    private final ReleaseGateway releaseGateway;
    private final SprintGateway sprintGateway;
    private final ProjectGateway projectGateway;

    public CreateReleaseUseCaseImpl(ReleaseGateway releaseGateway, SprintGateway sprintGateway, ProjectGateway projectGateway) {
        this.releaseGateway = releaseGateway;
        this.sprintGateway = sprintGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        ReleaseObject release = new ReleaseObject()
                .setProjectId(input.projectId())
                .setName(input.name().trim())
                .setDescription(input.description() != null ? input.description().trim() : "")
                .setStartDate(ReleaseSupport.normalizeDateString(input.startDate()))
                .setDueDate(ReleaseSupport.normalizeDateString(input.dueDate()));
        try {
            long id = releaseGateway.create(release);
            output.setResult(ReleaseSupport.loadReleaseDto(releaseGateway, sprintGateway, input.projectId(), id));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create release: " + e.getMessage(), e);
        }
    }
}