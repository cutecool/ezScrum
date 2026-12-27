package com.ezscrum.unplanned.application.usecase;

import java.util.List;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListUnplannedUseCase extends Usecase<ListUnplannedUseCase.Input, ResultOutput<List<UnplannedDto>>, UsecaseException> {
    record Input(long projectId, Long sprintId) implements com.ezscrum.shared.application.usecase.Input {}
}