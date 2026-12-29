package com.ezscrum.retrospective.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveGateway;
import com.ezscrum.retrospective.application.support.RetrospectiveSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteRetrospectiveUseCaseImpl implements DeleteRetrospectiveUseCase {

    private final RetrospectiveGateway retrospectiveGateway;

    public DeleteRetrospectiveUseCaseImpl(RetrospectiveGateway retrospectiveGateway) {
        this.retrospectiveGateway = retrospectiveGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        RetrospectiveSupport.requireRetrospective(retrospectiveGateway, input.projectId(), input.retroId());
        retrospectiveGateway.delete(input.retroId());
    }
}