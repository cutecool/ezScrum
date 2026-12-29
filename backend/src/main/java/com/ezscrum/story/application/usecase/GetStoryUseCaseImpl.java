package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;

public class GetStoryUseCaseImpl implements GetStoryUseCase {

    private final StoryGateway storyGateway;
    private final TagGateway tagGateway;
    private final AttachFileGateway attachFileGateway;

    public GetStoryUseCaseImpl(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway) {
        this.storyGateway = storyGateway;
        this.tagGateway = tagGateway;
        this.attachFileGateway = attachFileGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        output.setResult(StorySupport.loadStoryDto(storyGateway, tagGateway, attachFileGateway, input.projectId(), input.storyId()));
    }
}