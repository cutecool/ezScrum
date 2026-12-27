package com.ezscrum.report.application.usecase;

import com.ezscrum.report.application.service.ReportService.ScheduleReportDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetScheduleReportUseCase extends Usecase<GetScheduleReportUseCase.Input, ResultOutput<ScheduleReportDto>, UsecaseException> {
    record Input(long projectId, Long sprintId) implements com.ezscrum.shared.application.usecase.Input {}
}