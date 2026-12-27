package com.ezscrum.tag.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.tag.application.service.TagService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateTagUseCaseImpl implements UpdateTagUseCase {

    private final TagService tagService;

    public UpdateTagUseCaseImpl(TagService tagService) {
        this.tagService = tagService;
    }

    @Override
    public void execute(Input input, ResultOutput<TagDto> output) throws UsecaseException {
        output.setResult(tagService.updateTag(input.projectId(), input.tagId(), input.name()));
    }
}