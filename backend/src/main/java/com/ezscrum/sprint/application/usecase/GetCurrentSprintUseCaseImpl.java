package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.task.adapter.out.persistence.TaskDao;

public class GetCurrentSprintUseCaseImpl implements GetCurrentSprintUseCase {

    private final SprintDao sprintDao;
    private final ReleaseDao releaseDao;
    private final StoryDao storyDao;
    private final TaskDao taskDao;
    private final ProjectDao projectDao;

    public GetCurrentSprintUseCaseImpl(SprintDao sprintDao, ReleaseDao releaseDao,
                                       StoryDao storyDao, TaskDao taskDao, ProjectDao projectDao) {
        this.sprintDao = sprintDao;
        this.releaseDao = releaseDao;
        this.storyDao = storyDao;
        this.taskDao = taskDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        SprintObject sprint = SprintSupport.resolveCurrentOrLatestSprint(sprintDao, input.projectId());
        if (sprint == null) {
            throw new ResourceNotFoundException("No sprints found for project: " + input.projectId());
        }
        output.setResult(SprintSupport.toDetailedDto(input.projectId(), sprint, releaseDao, storyDao, taskDao));
    }
}