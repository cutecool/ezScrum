package com.ezscrum.project.application.usecase;

import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetProjectUseCase extends Usecase<GetProjectUseCase.Input, ResultOutput<ProjectDto>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}