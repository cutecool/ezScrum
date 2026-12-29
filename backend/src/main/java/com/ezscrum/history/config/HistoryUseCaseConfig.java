package com.ezscrum.history.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.usecase.GetIssueHistoriesUseCase;
import com.ezscrum.history.application.usecase.GetIssueHistoriesUseCaseImpl;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;

@Configuration(proxyBeanMethods = false)
public class HistoryUseCaseConfig {

    @Bean
    public GetIssueHistoriesUseCase getIssueHistoriesUseCase(HistoryGateway historyGateway,
                                                             AccountGateway accountGateway,
                                                             StoryGateway storyGateway,
                                                             TaskGateway taskGateway) {
        return new GetIssueHistoriesUseCaseImpl(historyGateway, accountGateway, storyGateway, taskGateway);
    }
}