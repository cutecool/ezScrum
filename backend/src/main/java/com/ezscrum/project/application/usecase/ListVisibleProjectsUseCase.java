package com.ezscrum.project.application.usecase;

import java.util.List;
import java.util.Set;
import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListVisibleProjectsUseCase extends Usecase<ListVisibleProjectsUseCase.Input, ResultOutput<List<ProjectDto>>, UsecaseException> {
    record Input(boolean isSystemAdmin, Set<Long> allowedProjectIds) implements com.ezscrum.shared.application.usecase.Input {}
}