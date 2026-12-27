package com.ezscrum.report.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.report.application.service.ReportService.RemainingWorkSummaryDto;
import com.ezscrum.report.application.service.ReportService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class GetRemainingWorkReportUseCaseImpl implements GetRemainingWorkReportUseCase {

    private final ReportService reportService;

    public GetRemainingWorkReportUseCaseImpl(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    public void execute(Input input, ResultOutput<RemainingWorkSummaryDto> output) throws UsecaseException {
        output.setResult(reportService.getRemainingWorkReport(input.projectId(), input.sprintId(), input.category()));
    }
}