package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.application.support.TagSupport;

public class AddStoryTagUseCaseImpl implements AddStoryTagUseCase {

    private final StoryGateway storyGateway;
    private final TagGateway tagGateway;
    private final AttachFileGateway attachFileGateway;

    public AddStoryTagUseCaseImpl(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway) {
        this.storyGateway = storyGateway;
        this.tagGateway = tagGateway;
        this.attachFileGateway = attachFileGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        StorySupport.requireStory(storyGateway, input.projectId(), input.storyId());
        TagSupport.requireTag(tagGateway, input.projectId(), input.tagId());
        try {
            boolean alreadyTagged = tagGateway.getTagsOfStory(input.storyId()).stream()
                    .anyMatch(t -> t.getObjectId() == input.tagId());
            if (!alreadyTagged) {
                tagGateway.addTagToStory(input.storyId(), input.tagId(), input.projectId());
            }
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to attach tag: " + e.getMessage(), e);
        }
        output.setResult(StorySupport.loadStoryDto(storyGateway, tagGateway, attachFileGateway, input.projectId(), input.storyId()));
    }
}