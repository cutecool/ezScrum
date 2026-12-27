package com.ezscrum.retrospective.application.usecase;

import java.util.List;
import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListRetrospectivesUseCase extends Usecase<ListRetrospectivesUseCase.Input, ResultOutput<List<RetrospectiveDto>>, UsecaseException> {
    record Input(long projectId, Long sprintId) implements com.ezscrum.shared.application.usecase.Input {}
}