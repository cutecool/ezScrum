package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ScrumRoleDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.project.domain.model.ScrumRole;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateScrumRoleUseCaseImpl implements UpdateScrumRoleUseCase {

    private final ProjectGateway projectGateway;

    public UpdateScrumRoleUseCaseImpl(ProjectGateway projectGateway) {
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<ScrumRoleDto> output) throws UsecaseException {
        ProjectObject project = ProjectSupport.requireProject(projectGateway, input.projectId());
        ScrumRoleDto dto = input.permissions();
        ScrumRole sr = new ScrumRole(input.role());
        sr.setAccessProductBacklog(dto.accessProductBacklog());
        sr.setAccessReleasePlan(dto.accessReleasePlan());
        sr.setAccessSprintPlan(dto.accessSprintPlan());
        sr.setAccessSprintBacklog(dto.accessSprintBacklog());
        sr.setAccessTaskBoard(dto.accessTaskBoard());
        sr.setAccessUnplannedItem(dto.accessUnplannedItem());
        sr.setAccessRetrospective(dto.accessRetrospective());
        sr.setReadReport(dto.readReport());
        sr.setEditProject(dto.editProject());
        boolean updated = projectGateway.updateScrumRole(input.projectId(), input.role(), sr);
        if (!updated) {
            projectGateway.createScrumRole(input.projectId(), input.role(), sr);
        }
        ScrumRole reloaded = projectGateway.getScrumRole(input.projectId(), project.getName(), input.role());
        output.setResult(ScrumRoleDto.from(input.role(), reloaded != null ? reloaded : sr));
    }
}