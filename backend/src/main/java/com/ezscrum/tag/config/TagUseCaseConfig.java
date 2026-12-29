package com.ezscrum.tag.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.usecase.CreateTagUseCase;
import com.ezscrum.tag.application.usecase.CreateTagUseCaseImpl;
import com.ezscrum.tag.application.usecase.DeleteTagUseCase;
import com.ezscrum.tag.application.usecase.DeleteTagUseCaseImpl;
import com.ezscrum.tag.application.usecase.ListTagsUseCase;
import com.ezscrum.tag.application.usecase.ListTagsUseCaseImpl;
import com.ezscrum.tag.application.usecase.UpdateTagUseCase;
import com.ezscrum.tag.application.usecase.UpdateTagUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class TagUseCaseConfig {

    @Bean
    public CreateTagUseCase createTagUseCase(TagDao tagDao, ProjectDao projectDao) {
        return new CreateTagUseCaseImpl(tagDao, projectDao);
    }

    @Bean
    public DeleteTagUseCase deleteTagUseCase(TagDao tagDao) {
        return new DeleteTagUseCaseImpl(tagDao);
    }

    @Bean
    public ListTagsUseCase listTagsUseCase(TagDao tagDao, ProjectDao projectDao) {
        return new ListTagsUseCaseImpl(tagDao, projectDao);
    }

    @Bean
    public UpdateTagUseCase updateTagUseCase(TagDao tagDao) {
        return new UpdateTagUseCaseImpl(tagDao);
    }
}