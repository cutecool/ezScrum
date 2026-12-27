package com.ezscrum.sprint.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class MoveSprintUseCaseImpl implements MoveSprintUseCase {

    private final SprintService sprintService;

    public MoveSprintUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<SprintDto>> output) throws UsecaseException {
        output.setResult(sprintService.moveSprint(input.projectId(), input.oldSprintId(), input.newSprintId()));
    }
}