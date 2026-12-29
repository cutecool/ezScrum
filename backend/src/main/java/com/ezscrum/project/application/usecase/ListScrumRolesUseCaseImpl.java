package com.ezscrum.project.application.usecase;

import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ScrumRoleDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.project.domain.model.ScrumRole;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListScrumRolesUseCaseImpl implements ListScrumRolesUseCase {

    private final ProjectGateway projectGateway;

    public ListScrumRolesUseCaseImpl(ProjectGateway projectGateway) {
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ScrumRoleDto>> output) throws UsecaseException {
        ProjectObject project = ProjectSupport.requireProject(projectGateway, input.projectId());
        List<ScrumRoleDto> result = new ArrayList<>();
        for (RoleEnum role : RoleEnum.values()) {
            if (role == RoleEnum.DISABLE) {
                continue;
            }
            ScrumRole sr = projectGateway.getScrumRole(input.projectId(), project.getName(), role);
            if (sr == null) {
                sr = new ScrumRole(role);
            }
            result.add(ScrumRoleDto.from(role, sr));
        }
        output.setResult(result);
    }
}