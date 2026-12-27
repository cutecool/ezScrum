package com.ezscrum.retrospective.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.retrospective.application.service.RetrospectiveService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListRetrospectivesUseCaseImpl implements ListRetrospectivesUseCase {

    private final RetrospectiveService retrospectiveService;

    public ListRetrospectivesUseCaseImpl(RetrospectiveService retrospectiveService) {
        this.retrospectiveService = retrospectiveService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<RetrospectiveDto>> output) throws UsecaseException {
        output.setResult(retrospectiveService.listRetrospectives(input.projectId(), input.sprintId()));
    }
}