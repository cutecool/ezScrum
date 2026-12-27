package com.ezscrum.story.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListStoriesUseCaseImpl implements ListStoriesUseCase {

    private final StoryService storyService;

    public ListStoriesUseCaseImpl(StoryService storyService) {
        this.storyService = storyService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<StoryDto>> output) throws UsecaseException {
        output.setResult(storyService.listStories(input.projectId(), input.sprintId(), input.unassignedOnly()));
    }
}