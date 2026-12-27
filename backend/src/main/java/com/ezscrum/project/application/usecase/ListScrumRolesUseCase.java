package com.ezscrum.project.application.usecase;

import java.util.List;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListScrumRolesUseCase extends Usecase<ListScrumRolesUseCase.Input, ResultOutput<List<ScrumRoleDto>>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}