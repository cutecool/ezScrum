package com.ezscrum.story.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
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
import com.ezscrum.tag.adapter.out.persistence.TagDao;

@Configuration(proxyBeanMethods = false)
public class StoryUseCaseConfig {

    @Bean
    public AddStoryTagUseCase addStoryTagUseCase(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao) {
        return new AddStoryTagUseCaseImpl(storyDao, tagDao, attachFileDao);
    }

    @Bean
    public CreateStoryUseCase createStoryUseCase(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao,
                                                 ProjectDao projectDao, HistoryDao historyDao) {
        return new CreateStoryUseCaseImpl(storyDao, tagDao, attachFileDao, projectDao, historyDao);
    }

    @Bean
    public DeleteStoryUseCase deleteStoryUseCase(StoryDao storyDao, HistoryDao historyDao) {
        return new DeleteStoryUseCaseImpl(storyDao, historyDao);
    }

    @Bean
    public GetStoryUseCase getStoryUseCase(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao) {
        return new GetStoryUseCaseImpl(storyDao, tagDao, attachFileDao);
    }

    @Bean
    public ListStoriesUseCase listStoriesUseCase(StoryDao storyDao, TagDao tagDao,
                                                 AttachFileDao attachFileDao, ProjectDao projectDao) {
        return new ListStoriesUseCaseImpl(storyDao, tagDao, attachFileDao, projectDao);
    }

    @Bean
    public RemoveStoryTagUseCase removeStoryTagUseCase(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao) {
        return new RemoveStoryTagUseCaseImpl(storyDao, tagDao, attachFileDao);
    }

    @Bean
    public UpdateStoryUseCase updateStoryUseCase(StoryDao storyDao, TagDao tagDao,
                                                 AttachFileDao attachFileDao, HistoryDao historyDao) {
        return new UpdateStoryUseCaseImpl(storyDao, tagDao, attachFileDao, historyDao);
    }
}