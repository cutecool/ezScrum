package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.task.adapter.out.persistence.TaskDao;

public class GetSprintUseCaseImpl implements GetSprintUseCase {

    private final SprintDao sprintDao;
    private final ReleaseDao releaseDao;
    private final StoryDao storyDao;
    private final TaskDao taskDao;

    public GetSprintUseCaseImpl(SprintDao sprintDao, ReleaseDao releaseDao, StoryDao storyDao, TaskDao taskDao) {
        this.sprintDao = sprintDao;
        this.releaseDao = releaseDao;
        this.storyDao = storyDao;
        this.taskDao = taskDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        SprintObject sprint = SprintSupport.requireSprint(sprintDao, input.projectId(), input.sprintId());
        output.setResult(SprintSupport.toDetailedDto(input.projectId(), sprint, releaseDao, storyDao, taskDao));
    }
}