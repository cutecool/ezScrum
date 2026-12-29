package com.ezscrum.retrospective.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveDao;
import com.ezscrum.retrospective.application.support.RetrospectiveSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteRetrospectiveUseCaseImpl implements DeleteRetrospectiveUseCase {

    private final RetrospectiveDao retrospectiveDao;

    public DeleteRetrospectiveUseCaseImpl(RetrospectiveDao retrospectiveDao) {
        this.retrospectiveDao = retrospectiveDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        RetrospectiveSupport.requireRetrospective(retrospectiveDao, input.projectId(), input.retroId());
        retrospectiveDao.delete(input.retroId());
    }
}