package com.ezscrum.history.application.usecase;

import java.util.List;

import com.ezscrum.history.application.service.HistoryService.HistoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;

public interface GetIssueHistoriesUseCase
        extends Usecase<GetIssueHistoriesUseCase.Input, ResultOutput<List<HistoryDto>>, UsecaseException> {

    record Input(long projectId, IssueType issueType, long issueId)
            implements com.ezscrum.shared.application.usecase.Input {
    }
}