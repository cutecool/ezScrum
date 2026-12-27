package com.ezscrum.report.application.usecase;

import com.ezscrum.report.application.service.ReportService.RemainingWorkSummaryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetRemainingWorkReportUseCase extends Usecase<GetRemainingWorkReportUseCase.Input, ResultOutput<RemainingWorkSummaryDto>, UsecaseException> {
    record Input(long projectId, Long sprintId, String category) implements com.ezscrum.shared.application.usecase.Input {}
}