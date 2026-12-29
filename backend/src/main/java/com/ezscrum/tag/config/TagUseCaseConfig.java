package com.ezscrum.tag.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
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
    public CreateTagUseCase createTagUseCase(TagGateway tagGateway, ProjectGateway projectGateway) {
        return new CreateTagUseCaseImpl(tagGateway, projectGateway);
    }

    @Bean
    public DeleteTagUseCase deleteTagUseCase(TagGateway tagGateway) {
        return new DeleteTagUseCaseImpl(tagGateway);
    }

    @Bean
    public ListTagsUseCase listTagsUseCase(TagGateway tagGateway, ProjectGateway projectGateway) {
        return new ListTagsUseCaseImpl(tagGateway, projectGateway);
    }

    @Bean
    public UpdateTagUseCase updateTagUseCase(TagGateway tagGateway) {
        return new UpdateTagUseCaseImpl(tagGateway);
    }
}