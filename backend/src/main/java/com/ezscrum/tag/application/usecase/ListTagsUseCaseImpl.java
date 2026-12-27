package com.ezscrum.tag.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.tag.application.service.TagService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListTagsUseCaseImpl implements ListTagsUseCase {

    private final TagService tagService;

    public ListTagsUseCaseImpl(TagService tagService) {
        this.tagService = tagService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<TagDto>> output) throws UsecaseException {
        output.setResult(tagService.listTags(input.projectId()));
    }
}