package com.ezscrum.report.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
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
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.usecase.CreateStoryUseCase;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;

@Configuration(proxyBeanMethods = false)
public class ReportUseCaseConfig {

    @Bean
    public ExportStoriesCsvUseCase exportStoriesCsvUseCase(ListStoriesUseCase listStoriesUseCase) {
        return new ExportStoriesCsvUseCaseImpl(listStoriesUseCase);
    }

    @Bean
    public GetBurndownReportUseCase getBurndownReportUseCase(SprintGateway sprintGateway, StoryGateway storyGateway,
                                                             TaskGateway taskGateway, HistoryGateway historyGateway) {
        return new GetBurndownReportUseCaseImpl(sprintGateway, storyGateway, taskGateway, historyGateway);
    }

    @Bean
    public GetReleaseBurndownReportUseCase getReleaseBurndownReportUseCase(ReleaseGateway releaseGateway, SprintGateway sprintGateway,
                                                                           StoryGateway storyGateway, HistoryGateway historyGateway) {
        return new GetReleaseBurndownReportUseCaseImpl(releaseGateway, sprintGateway, storyGateway, historyGateway);
    }

    @Bean
    public GetRemainingWorkReportUseCase getRemainingWorkReportUseCase(SprintGateway sprintGateway, StoryGateway storyGateway,
                                                                       TaskGateway taskGateway, UnplannedGateway unplannedGateway) {
        return new GetRemainingWorkReportUseCaseImpl(sprintGateway, storyGateway, taskGateway, unplannedGateway);
    }

    @Bean
    public GetScheduleReportUseCase getScheduleReportUseCase(SprintGateway sprintGateway, StoryGateway storyGateway,
                                                             TaskGateway taskGateway, AccountGateway accountGateway) {
        return new GetScheduleReportUseCaseImpl(sprintGateway, storyGateway, taskGateway, accountGateway);
    }

    @Bean
    public ImportStoriesCsvUseCase importStoriesCsvUseCase(CreateStoryUseCase createStoryUseCase) {
        return new ImportStoriesCsvUseCaseImpl(createStoryUseCase);
    }
}