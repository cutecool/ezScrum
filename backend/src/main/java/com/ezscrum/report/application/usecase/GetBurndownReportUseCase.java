package com.ezscrum.report.application.usecase;

import com.ezscrum.report.application.service.ReportService.BurndownReportDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetBurndownReportUseCase extends Usecase<GetBurndownReportUseCase.Input, ResultOutput<BurndownReportDto>, UsecaseException> {
    record Input(long projectId, Long sprintId, String type) implements com.ezscrum.shared.application.usecase.Input {}
}