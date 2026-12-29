package com.ezscrum.retrospective.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveDao;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.application.support.RetrospectiveSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetRetrospectiveUseCaseImpl implements GetRetrospectiveUseCase {

    private final RetrospectiveDao retrospectiveDao;

    public GetRetrospectiveUseCaseImpl(RetrospectiveDao retrospectiveDao) {
        this.retrospectiveDao = retrospectiveDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<RetrospectiveDto> output) throws UsecaseException {
        output.setResult(RetrospectiveDto.from(
                RetrospectiveSupport.requireRetrospective(retrospectiveDao, input.projectId(), input.retroId())));
    }
}