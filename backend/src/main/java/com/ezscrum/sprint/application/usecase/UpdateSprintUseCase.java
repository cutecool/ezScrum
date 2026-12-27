package com.ezscrum.sprint.application.usecase;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateSprintUseCase extends Usecase<UpdateSprintUseCase.Input, ResultOutput<SprintDto>, UsecaseException> {
    record Input(long projectId, long sprintId, String goal, Integer interval, Integer members, Integer availableHours, Integer focusFactor, String startDate, String endDate, String demoDate, String demoPlace, String dailyInfo) implements com.ezscrum.shared.application.usecase.Input {}
}