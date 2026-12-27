package com.ezscrum.retrospective.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.retrospective.application.service.RetrospectiveService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteRetrospectiveUseCaseImpl implements DeleteRetrospectiveUseCase {

    private final RetrospectiveService retrospectiveService;

    public DeleteRetrospectiveUseCaseImpl(RetrospectiveService retrospectiveService) {
        this.retrospectiveService = retrospectiveService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        retrospectiveService.deleteRetrospective(input.projectId(), input.retroId());
    }
}