package com.ezscrum.unplanned.application.usecase;

import java.util.List;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateUnplannedUseCase extends Usecase<UpdateUnplannedUseCase.Input, ResultOutput<UnplannedDto>, UsecaseException> {
    record Input(long projectId, long unplannedId, Long sprintId, String name, Long handlerId, Integer estimation, Integer actual, UnplannedStatus status, String notes, List<Long> partnerIds) implements com.ezscrum.shared.application.usecase.Input {}
}