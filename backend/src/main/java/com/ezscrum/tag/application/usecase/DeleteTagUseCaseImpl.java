package com.ezscrum.tag.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.application.support.TagSupport;

public class DeleteTagUseCaseImpl implements DeleteTagUseCase {

    private final TagGateway tagGateway;

    public DeleteTagUseCaseImpl(TagGateway tagGateway) {
        this.tagGateway = tagGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        TagSupport.requireTag(tagGateway, input.projectId(), input.tagId());
        tagGateway.delete(input.tagId());
    }
}