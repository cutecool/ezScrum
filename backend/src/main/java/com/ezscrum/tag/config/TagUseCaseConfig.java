package com.ezscrum.tag.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.tag.application.service.TagService;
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
    public CreateTagUseCase createTagUseCase(TagService tagService) {
        return new CreateTagUseCaseImpl(tagService);
    }

    @Bean
    public DeleteTagUseCase deleteTagUseCase(TagService tagService) {
        return new DeleteTagUseCaseImpl(tagService);
    }

    @Bean
    public ListTagsUseCase listTagsUseCase(TagService tagService) {
        return new ListTagsUseCaseImpl(tagService);
    }

    @Bean
    public UpdateTagUseCase updateTagUseCase(TagService tagService) {
        return new UpdateTagUseCaseImpl(tagService);
    }
}