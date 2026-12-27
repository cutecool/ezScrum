package com.ezscrum.report.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.report.application.service.ReportService.ReleaseBurndownReportDto;
import com.ezscrum.report.application.service.ReportService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class GetReleaseBurndownReportUseCaseImpl implements GetReleaseBurndownReportUseCase {

    private final ReportService reportService;

    public GetReleaseBurndownReportUseCaseImpl(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    public void execute(Input input, ResultOutput<ReleaseBurndownReportDto> output) throws UsecaseException {
        output.setResult(reportService.getReleaseBurndownReport(input.projectId(), input.releaseId()));
    }
}