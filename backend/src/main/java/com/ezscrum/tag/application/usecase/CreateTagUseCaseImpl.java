package com.ezscrum.tag.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.tag.application.service.TagService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class CreateTagUseCaseImpl implements CreateTagUseCase {

    private final TagService tagService;

    public CreateTagUseCaseImpl(TagService tagService) {
        this.tagService = tagService;
    }

    @Override
    public void execute(Input input, ResultOutput<TagDto> output) throws UsecaseException {
        output.setResult(tagService.createTag(input.projectId(), input.name()));
    }
}