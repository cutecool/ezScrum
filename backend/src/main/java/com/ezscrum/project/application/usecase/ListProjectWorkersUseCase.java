package com.ezscrum.project.application.usecase;

import java.util.List;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListProjectWorkersUseCase extends Usecase<ListProjectWorkersUseCase.Input, ResultOutput<List<ProjectMemberDto>>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}