package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;

public class CreateProjectUseCaseImpl implements CreateProjectUseCase {

    private final ProjectGateway projectGateway;

    public CreateProjectUseCaseImpl(ProjectGateway projectGateway) {
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(rollbackFor = GatewayCheckException.class)
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        String trimmedName = input.name().trim();
        if ("system".equalsIgnoreCase(trimmedName)) {
            throw new IllegalArgumentException("Project name 'system' is reserved");
        }
        if (projectGateway.get(trimmedName) != null) {
            throw new ConflictException("Project name already exists: " + trimmedName);
        }
        ProjectObject project = new ProjectObject(trimmedName)
                .setComment(input.comment() != null ? input.comment().trim() : "")
                .setManager(input.manager() != null ? input.manager().trim() : "")
                .setAttachFileSize(input.attachFileSize() != null && input.attachFileSize() > 0 ? input.attachFileSize() : 2L);
        try {
            long id = projectGateway.create(project);
            output.setResult(ProjectDto.from(ProjectSupport.requireProject(projectGateway, id)));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create project: " + e.getMessage(), e);
        }
    }
}