package com.ezscrum.report.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.report.application.service.ReportService;
import com.ezscrum.report.application.usecase.ExportStoriesCsvUseCase;
import com.ezscrum.report.application.usecase.ExportStoriesCsvUseCaseImpl;
import com.ezscrum.report.application.usecase.GetBurndownReportUseCase;
import com.ezscrum.report.application.usecase.GetBurndownReportUseCaseImpl;
import com.ezscrum.report.application.usecase.GetReleaseBurndownReportUseCase;
import com.ezscrum.report.application.usecase.GetReleaseBurndownReportUseCaseImpl;
import com.ezscrum.report.application.usecase.GetRemainingWorkReportUseCase;
import com.ezscrum.report.application.usecase.GetRemainingWorkReportUseCaseImpl;
import com.ezscrum.report.application.usecase.GetScheduleReportUseCase;
import com.ezscrum.report.application.usecase.GetScheduleReportUseCaseImpl;
import com.ezscrum.report.application.usecase.ImportStoriesCsvUseCase;
import com.ezscrum.report.application.usecase.ImportStoriesCsvUseCaseImpl;
import com.ezscrum.story.application.service.StoryService;

@Configuration(proxyBeanMethods = false)
public class ReportUseCaseConfig {

    @Bean
    public GetBurndownReportUseCase getBurndownReportUseCase(ReportService reportService) {
        return new GetBurndownReportUseCaseImpl(reportService);
    }

    @Bean
    public GetReleaseBurndownReportUseCase getReleaseBurndownReportUseCase(ReportService reportService) {
        return new GetReleaseBurndownReportUseCaseImpl(reportService);
    }

    @Bean
    public GetRemainingWorkReportUseCase getRemainingWorkReportUseCase(ReportService reportService) {
        return new GetRemainingWorkReportUseCaseImpl(reportService);
    }

    @Bean
    public GetScheduleReportUseCase getScheduleReportUseCase(ReportService reportService) {
        return new GetScheduleReportUseCaseImpl(reportService);
    }

    @Bean
    public ExportStoriesCsvUseCase exportStoriesCsvUseCase(StoryService storyService) {
        return new ExportStoriesCsvUseCaseImpl(storyService);
    }

    @Bean
    public ImportStoriesCsvUseCase importStoriesCsvUseCase(StoryService storyService) {
        return new ImportStoriesCsvUseCaseImpl(storyService);
    }
}