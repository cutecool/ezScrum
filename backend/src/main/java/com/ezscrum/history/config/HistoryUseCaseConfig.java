package com.ezscrum.history.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.history.application.service.HistoryService;
import com.ezscrum.history.application.usecase.GetIssueHistoriesUseCase;
import com.ezscrum.history.application.usecase.GetIssueHistoriesUseCaseImpl;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.task.application.service.TaskService;

@Configuration(proxyBeanMethods = false)
public class HistoryUseCaseConfig {

    @Bean
    public GetIssueHistoriesUseCase getIssueHistoriesUseCase(HistoryService historyService,
                                                             StoryService storyService,
                                                             TaskService taskService) {
        return new GetIssueHistoriesUseCaseImpl(historyService, storyService, taskService);
    }
}