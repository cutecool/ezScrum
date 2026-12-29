package com.ezscrum.sprint.application.usecase;

import java.util.Date;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.task.adapter.out.persistence.TaskDao;

public class CreateSprintUseCaseImpl implements CreateSprintUseCase {

    private final SprintDao sprintDao;
    private final ReleaseDao releaseDao;
    private final StoryDao storyDao;
    private final TaskDao taskDao;
    private final ProjectDao projectDao;

    public CreateSprintUseCaseImpl(SprintDao sprintDao, ReleaseDao releaseDao,
                                   StoryDao storyDao, TaskDao taskDao, ProjectDao projectDao) {
        this.sprintDao = sprintDao;
        this.releaseDao = releaseDao;
        this.storyDao = storyDao;
        this.taskDao = taskDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        Date start = SprintSupport.parseDateOrDefault(input.startDate(), new Date());
        int resolvedInterval = input.interval() != null && input.interval() > 0 ? input.interval() : 2;
        Date end = SprintSupport.parseDateOrDefault(input.endDate(),
                new Date(start.getTime() + resolvedInterval * 7L * 24L * 3600_000L));
        Date demo = SprintSupport.parseDateOrDefault(input.demoDate(), end);

        SprintObject sprint = new SprintObject(input.projectId())
                .setGoal(input.goal() != null ? input.goal().trim() : "")
                .setInterval(resolvedInterval)
                .setMembers(input.members() != null ? input.members() : 0)
                .setAvailableHours(input.availableHours() != null ? input.availableHours() : 0)
                .setFocusFactor(input.focusFactor() != null ? input.focusFactor() : 100)
                .setStartDate(start)
                .setEndDate(end)
                .setDemoDate(demo)
                .setDemoPlace(input.demoPlace() != null ? input.demoPlace().trim() : "")
                .setDailyInfo(input.dailyInfo() != null ? input.dailyInfo().trim() : "");
        try {
            long id = sprintDao.create(sprint);
            SprintObject created = SprintSupport.requireSprint(sprintDao, input.projectId(), id);
            output.setResult(SprintSupport.toDetailedDto(input.projectId(), created, releaseDao, storyDao, taskDao));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create sprint: " + e.getMessage(), e);
        }
    }
}