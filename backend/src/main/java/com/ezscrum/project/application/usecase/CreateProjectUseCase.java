package com.ezscrum.project.application.usecase;

import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CreateProjectUseCase extends Usecase<CreateProjectUseCase.Input, ResultOutput<ProjectDto>, UsecaseException> {
    record Input(String name, String comment, String manager, Long attachFileSize) implements com.ezscrum.shared.application.usecase.Input {}
}