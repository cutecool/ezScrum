package com.ezscrum.tag.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.application.dto.TagDto;
import com.ezscrum.tag.application.support.TagSupport;
import com.ezscrum.tag.domain.model.TagObject;

public class CreateTagUseCaseImpl implements CreateTagUseCase {

    private final TagGateway tagGateway;
    private final ProjectGateway projectGateway;

    public CreateTagUseCaseImpl(TagGateway tagGateway, ProjectGateway projectGateway) {
        this.tagGateway = tagGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TagDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        String trimmed = input.name().trim();
        try {
            if (tagGateway.getTagByNameInSpecificProject(input.projectId(), trimmed) != null) {
                throw new ConflictException("Tag already exists in project: " + trimmed);
            }
            TagObject tag = new TagObject().setProjectId(input.projectId()).setName(trimmed);
            long id = tagGateway.create(tag);
            output.setResult(TagDto.from(TagSupport.requireTag(tagGateway, input.projectId(), id)));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create tag: " + e.getMessage(), e);
        }
    }
}