package com.ezscrum.story.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.usecase.AddStoryTagUseCase;
import com.ezscrum.story.application.usecase.AddStoryTagUseCaseImpl;
import com.ezscrum.story.application.usecase.CreateStoryUseCase;
import com.ezscrum.story.application.usecase.CreateStoryUseCaseImpl;
import com.ezscrum.story.application.usecase.DeleteStoryUseCase;
import com.ezscrum.story.application.usecase.DeleteStoryUseCaseImpl;
import com.ezscrum.story.application.usecase.GetStoryUseCase;
import com.ezscrum.story.application.usecase.GetStoryUseCaseImpl;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.story.application.usecase.ListStoriesUseCaseImpl;
import com.ezscrum.story.application.usecase.RemoveStoryTagUseCase;
import com.ezscrum.story.application.usecase.RemoveStoryTagUseCaseImpl;
import com.ezscrum.story.application.usecase.UpdateStoryUseCase;
import com.ezscrum.story.application.usecase.UpdateStoryUseCaseImpl;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;

@Configuration(proxyBeanMethods = false)
public class StoryUseCaseConfig {

    @Bean
    public AddStoryTagUseCase addStoryTagUseCase(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway) {
        return new AddStoryTagUseCaseImpl(storyGateway, tagGateway, attachFileGateway);
    }

    @Bean
    public CreateStoryUseCase createStoryUseCase(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway,
                                                 ProjectGateway projectGateway, HistoryGateway historyGateway) {
        return new CreateStoryUseCaseImpl(storyGateway, tagGateway, attachFileGateway, projectGateway, historyGateway);
    }

    @Bean
    public DeleteStoryUseCase deleteStoryUseCase(StoryGateway storyGateway, HistoryGateway historyGateway) {
        return new DeleteStoryUseCaseImpl(storyGateway, historyGateway);
    }

    @Bean
    public GetStoryUseCase getStoryUseCase(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway) {
        return new GetStoryUseCaseImpl(storyGateway, tagGateway, attachFileGateway);
    }

    @Bean
    public ListStoriesUseCase listStoriesUseCase(StoryGateway storyGateway, TagGateway tagGateway,
                                                 AttachFileGateway attachFileGateway, ProjectGateway projectGateway) {
        return new ListStoriesUseCaseImpl(storyGateway, tagGateway, attachFileGateway, projectGateway);
    }

    @Bean
    public RemoveStoryTagUseCase removeStoryTagUseCase(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway) {
        return new RemoveStoryTagUseCaseImpl(storyGateway, tagGateway, attachFileGateway);
    }

    @Bean
    public UpdateStoryUseCase updateStoryUseCase(StoryGateway storyGateway, TagGateway tagGateway,
                                                 AttachFileGateway attachFileGateway, HistoryGateway historyGateway) {
        return new UpdateStoryUseCaseImpl(storyGateway, tagGateway, attachFileGateway, historyGateway);
    }
}