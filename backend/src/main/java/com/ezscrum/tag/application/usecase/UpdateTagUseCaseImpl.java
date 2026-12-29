package com.ezscrum.tag.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.application.dto.TagDto;
import com.ezscrum.tag.application.support.TagSupport;
import com.ezscrum.tag.domain.model.TagObject;

public class UpdateTagUseCaseImpl implements UpdateTagUseCase {

    private final TagGateway tagGateway;

    public UpdateTagUseCaseImpl(TagGateway tagGateway) {
        this.tagGateway = tagGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TagDto> output) throws UsecaseException {
        TagObject existing = TagSupport.requireTag(tagGateway, input.projectId(), input.tagId());
        String trimmed = input.name().trim();
        try {
            TagObject conflict = tagGateway.getTagByNameInSpecificProject(input.projectId(), trimmed);
            if (conflict != null && conflict.getObjectId() != input.tagId()) {
                throw new ConflictException("Tag name already exists in project: " + trimmed);
            }
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to validate tag name: " + e.getMessage(), e);
        }
        existing.setName(trimmed);
        tagGateway.update(existing);
        output.setResult(TagDto.from(TagSupport.requireTag(tagGateway, input.projectId(), input.tagId())));
    }
}