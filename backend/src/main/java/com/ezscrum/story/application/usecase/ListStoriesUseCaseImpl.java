package com.ezscrum.story.application.usecase;

import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.domain.model.TagObject;

public class ListStoriesUseCaseImpl implements ListStoriesUseCase {

    private final StoryGateway storyGateway;
    private final TagGateway tagGateway;
    private final AttachFileGateway attachFileGateway;
    private final ProjectGateway projectGateway;

    public ListStoriesUseCaseImpl(StoryGateway storyGateway, TagGateway tagGateway,
                                  AttachFileGateway attachFileGateway, ProjectGateway projectGateway) {
        this.storyGateway = storyGateway;
        this.tagGateway = tagGateway;
        this.attachFileGateway = attachFileGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<StoryDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<StoryObject> stories;
            if (Boolean.TRUE.equals(input.unassignedOnly())) {
                stories = storyGateway.getStoriesWithoutSprint(input.projectId());
            } else if (input.sprintId() != null && input.sprintId() > 0) {
                stories = storyGateway.getStoriesBySprintId(input.sprintId()).stream()
                        .filter(s -> s.getProjectId() == input.projectId())
                        .toList();
            } else {
                stories = storyGateway.getStoriesByProjectId(input.projectId());
            }
            Map<Long, List<TagObject>> tagsByStory = tagGateway.getTagsGroupedByStoryId(input.projectId());
            Map<Long, List<AttachFileObject>> filesByStory = attachFileGateway.getStoryAttachFilesGroupedByStoryId(input.projectId());
            output.setResult(stories.stream()
                    .map(s -> StorySupport.toDto(
                            s,
                            tagsByStory.getOrDefault(s.getId(), List.of()),
                            filesByStory.getOrDefault(s.getId(), List.of())))
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list stories: " + e.getMessage(), e);
        }
    }
}