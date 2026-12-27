package com.ezscrum.retrospective.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.retrospective.application.service.RetrospectiveService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateRetrospectiveUseCaseImpl implements UpdateRetrospectiveUseCase {

    private final RetrospectiveService retrospectiveService;

    public UpdateRetrospectiveUseCaseImpl(RetrospectiveService retrospectiveService) {
        this.retrospectiveService = retrospectiveService;
    }

    @Override
    public void execute(Input input, ResultOutput<RetrospectiveDto> output) throws UsecaseException {
        output.setResult(retrospectiveService.updateRetrospective(input.projectId(), input.retroId(), input.sprintId(), input.name(), input.description(), input.type(), input.status()));
    }
}