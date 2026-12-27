package com.ezscrum.sprint.application.usecase;

import java.util.List;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListSprintsUseCase extends Usecase<ListSprintsUseCase.Input, ResultOutput<List<SprintDto>>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}