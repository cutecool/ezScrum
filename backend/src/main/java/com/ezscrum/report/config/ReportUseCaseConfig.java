package com.ezscrum.report.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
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
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.usecase.CreateStoryUseCase;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;

@Configuration(proxyBeanMethods = false)
public class ReportUseCaseConfig {

    @Bean
    public ExportStoriesCsvUseCase exportStoriesCsvUseCase(ListStoriesUseCase listStoriesUseCase) {
        return new ExportStoriesCsvUseCaseImpl(listStoriesUseCase);
    }

    @Bean
    public GetBurndownReportUseCase getBurndownReportUseCase(SprintDao sprintDao, StoryDao storyDao,
                                                             TaskDao taskDao, HistoryDao historyDao) {
        return new GetBurndownReportUseCaseImpl(sprintDao, storyDao, taskDao, historyDao);
    }

    @Bean
    public GetReleaseBurndownReportUseCase getReleaseBurndownReportUseCase(ReleaseDao releaseDao, SprintDao sprintDao,
                                                                           StoryDao storyDao, HistoryDao historyDao) {
        return new GetReleaseBurndownReportUseCaseImpl(releaseDao, sprintDao, storyDao, historyDao);
    }

    @Bean
    public GetRemainingWorkReportUseCase getRemainingWorkReportUseCase(SprintDao sprintDao, StoryDao storyDao,
                                                                       TaskDao taskDao, UnplannedDao unplannedDao) {
        return new GetRemainingWorkReportUseCaseImpl(sprintDao, storyDao, taskDao, unplannedDao);
    }

    @Bean
    public GetScheduleReportUseCase getScheduleReportUseCase(SprintDao sprintDao, StoryDao storyDao,
                                                             TaskDao taskDao, AccountDao accountDao) {
        return new GetScheduleReportUseCaseImpl(sprintDao, storyDao, taskDao, accountDao);
    }

    @Bean
    public ImportStoriesCsvUseCase importStoriesCsvUseCase(CreateStoryUseCase createStoryUseCase) {
        return new ImportStoriesCsvUseCaseImpl(createStoryUseCase);
    }
}