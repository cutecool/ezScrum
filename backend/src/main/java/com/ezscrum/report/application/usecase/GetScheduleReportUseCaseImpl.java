package com.ezscrum.report.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.report.application.service.ReportService.ScheduleReportDto;
import com.ezscrum.report.application.service.ReportService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class GetScheduleReportUseCaseImpl implements GetScheduleReportUseCase {

    private final ReportService reportService;

    public GetScheduleReportUseCaseImpl(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    public void execute(Input input, ResultOutput<ScheduleReportDto> output) throws UsecaseException {
        output.setResult(reportService.getScheduleReport(input.projectId(), input.sprintId()));
    }
}