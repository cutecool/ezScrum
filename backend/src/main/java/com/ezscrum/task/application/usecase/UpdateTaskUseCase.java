package com.ezscrum.task.application.usecase;

import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateTaskUseCase extends Usecase<UpdateTaskUseCase.Input, ResultOutput<TaskDto>, UsecaseException> {
    record Input(long projectId, long taskId, String name, Long handlerId, Double estimate, Double remains, Double actual, TaskStatus status, String notes, Long storyId, boolean updateStory, List<Long> partnerIds, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}