package com.ezscrum.story.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.story.application.service.StoryService;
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

@Configuration(proxyBeanMethods = false)
public class StoryUseCaseConfig {

    @Bean
    public AddStoryTagUseCase addStoryTagUseCase(StoryService storyService) {
        return new AddStoryTagUseCaseImpl(storyService);
    }

    @Bean
    public CreateStoryUseCase createStoryUseCase(StoryService storyService) {
        return new CreateStoryUseCaseImpl(storyService);
    }

    @Bean
    public DeleteStoryUseCase deleteStoryUseCase(StoryService storyService) {
        return new DeleteStoryUseCaseImpl(storyService);
    }

    @Bean
    public GetStoryUseCase getStoryUseCase(StoryService storyService) {
        return new GetStoryUseCaseImpl(storyService);
    }

    @Bean
    public ListStoriesUseCase listStoriesUseCase(StoryService storyService) {
        return new ListStoriesUseCaseImpl(storyService);
    }

    @Bean
    public RemoveStoryTagUseCase removeStoryTagUseCase(StoryService storyService) {
        return new RemoveStoryTagUseCaseImpl(storyService);
    }

    @Bean
    public UpdateStoryUseCase updateStoryUseCase(StoryService storyService) {
        return new UpdateStoryUseCaseImpl(storyService);
    }
}