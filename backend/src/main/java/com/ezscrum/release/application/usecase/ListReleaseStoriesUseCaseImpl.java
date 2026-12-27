package com.ezscrum.release.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.release.application.service.ReleaseService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListReleaseStoriesUseCaseImpl implements ListReleaseStoriesUseCase {

    private final ReleaseService releaseService;

    public ListReleaseStoriesUseCaseImpl(ReleaseService releaseService) {
        this.releaseService = releaseService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<StoryDto>> output) throws UsecaseException {
        output.setResult(releaseService.listReleaseStories(input.projectId(), input.releaseId()));
    }
}