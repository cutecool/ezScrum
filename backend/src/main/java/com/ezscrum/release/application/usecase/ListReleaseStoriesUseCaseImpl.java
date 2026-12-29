package com.ezscrum.release.application.usecase;

import java.util.List;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;

public class ListReleaseStoriesUseCaseImpl implements ListReleaseStoriesUseCase {

    private final ReleaseGateway releaseGateway;
    private final SprintGateway sprintGateway;
    private final ListStoriesUseCase listStoriesUseCase;

    public ListReleaseStoriesUseCaseImpl(ReleaseGateway releaseGateway, SprintGateway sprintGateway, ListStoriesUseCase listStoriesUseCase) {
        this.releaseGateway = releaseGateway;
        this.sprintGateway = sprintGateway;
        this.listStoriesUseCase = listStoriesUseCase;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<StoryDto>> output) throws UsecaseException {
        ReleaseDto release = ReleaseSupport.loadReleaseDto(releaseGateway, sprintGateway, input.projectId(), input.releaseId());
        Set<Long> sprintIdSet = Set.copyOf(release.sprintIds());
        if (sprintIdSet.isEmpty()) {
            output.setResult(List.of());
            return;
        }
        ResultOutput<List<StoryDto>> allStoriesOut = new ResultOutput<>();
        listStoriesUseCase.execute(new ListStoriesUseCase.Input(input.projectId(), null, false), allStoriesOut);
        output.setResult(allStoriesOut.getResult().stream()
                .filter(s -> s.sprintId() != null && sprintIdSet.contains(s.sprintId()))
                .toList());
    }
}