package com.ezscrum.task.application.usecase;

import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CheckOutTaskUseCase extends Usecase<CheckOutTaskUseCase.Input, ResultOutput<TaskDto>, UsecaseException> {
    record Input(long projectId, long taskId, long handlerId, List<Long> partnerIds, String notes, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}