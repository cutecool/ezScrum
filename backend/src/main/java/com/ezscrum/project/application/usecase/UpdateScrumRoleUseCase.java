package com.ezscrum.project.application.usecase;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateScrumRoleUseCase extends Usecase<UpdateScrumRoleUseCase.Input, ResultOutput<ScrumRoleDto>, UsecaseException> {
    record Input(long projectId, RoleEnum role, ScrumRoleDto permissions) implements com.ezscrum.shared.application.usecase.Input {}
}