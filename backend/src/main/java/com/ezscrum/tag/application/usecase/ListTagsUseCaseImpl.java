package com.ezscrum.tag.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.application.dto.TagDto;

public class ListTagsUseCaseImpl implements ListTagsUseCase {

    private final TagGateway tagGateway;
    private final ProjectGateway projectGateway;

    public ListTagsUseCaseImpl(TagGateway tagGateway, ProjectGateway projectGateway) {
        this.tagGateway = tagGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<TagDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            output.setResult(tagGateway.getTagsOfProject(input.projectId()).stream().map(TagDto::from).toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list tags: " + e.getMessage(), e);
        }
    }
}