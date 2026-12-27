package com.ezscrum.tag.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.tag.application.service.TagService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteTagUseCaseImpl implements DeleteTagUseCase {

    private final TagService tagService;

    public DeleteTagUseCaseImpl(TagService tagService) {
        this.tagService = tagService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        tagService.deleteTag(input.projectId(), input.tagId());
    }
}