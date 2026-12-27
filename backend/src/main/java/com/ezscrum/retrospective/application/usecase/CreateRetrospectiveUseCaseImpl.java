package com.ezscrum.retrospective.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.retrospective.application.service.RetrospectiveService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class CreateRetrospectiveUseCaseImpl implements CreateRetrospectiveUseCase {

    private final RetrospectiveService retrospectiveService;

    public CreateRetrospectiveUseCaseImpl(RetrospectiveService retrospectiveService) {
        this.retrospectiveService = retrospectiveService;
    }

    @Override
    public void execute(Input input, ResultOutput<RetrospectiveDto> output) throws UsecaseException {
        output.setResult(retrospectiveService.createRetrospective(input.projectId(), input.sprintId(), input.name(), input.description(), input.type(), input.status()));
    }
}