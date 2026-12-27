package com.ezscrum.task.application.usecase;

import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CreateTaskUseCase extends Usecase<CreateTaskUseCase.Input, ResultOutput<TaskDto>, UsecaseException> {
    record Input(long projectId, Long storyId, String name, Double estimate, String notes, Long handlerId, List<Long> partnerIds, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}