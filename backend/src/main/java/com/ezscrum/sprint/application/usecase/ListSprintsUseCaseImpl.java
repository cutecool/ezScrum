package com.ezscrum.sprint.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListSprintsUseCaseImpl implements ListSprintsUseCase {

    private final SprintService sprintService;

    public ListSprintsUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<SprintDto>> output) throws UsecaseException {
        output.setResult(sprintService.listSprints(input.projectId()));
    }
}