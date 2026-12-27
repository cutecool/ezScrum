package com.ezscrum.report.application.usecase;

import com.ezscrum.report.application.service.ReportService.ReleaseBurndownReportDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetReleaseBurndownReportUseCase extends Usecase<GetReleaseBurndownReportUseCase.Input, ResultOutput<ReleaseBurndownReportDto>, UsecaseException> {
    record Input(long projectId, long releaseId) implements com.ezscrum.shared.application.usecase.Input {}
}