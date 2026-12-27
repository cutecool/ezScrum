package com.ezscrum.report.application.usecase;


import com.ezscrum.report.application.service.ReportService.BurndownReportDto;
import com.ezscrum.report.application.service.ReportService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetBurndownReportUseCaseImpl implements GetBurndownReportUseCase {

    private final ReportService reportService;

    public GetBurndownReportUseCaseImpl(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    public void execute(Input input, ResultOutput<BurndownReportDto> output) throws UsecaseException {
        output.setResult(reportService.getBurndownReport(input.projectId(), input.sprintId(), input.type()));
    }
}