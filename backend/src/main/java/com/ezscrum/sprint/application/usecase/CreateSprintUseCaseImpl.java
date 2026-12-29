package com.ezscrum.sprint.application.usecase;

import java.util.Date;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;

public class CreateSprintUseCaseImpl implements CreateSprintUseCase {

    private final SprintGateway sprintGateway;
    private final ReleaseGateway releaseGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;
    private final ProjectGateway projectGateway;

    public CreateSprintUseCaseImpl(SprintGateway sprintGateway, ReleaseGateway releaseGateway,
                                   StoryGateway storyGateway, TaskGateway taskGateway, ProjectGateway projectGateway) {
        this.sprintGateway = sprintGateway;
        this.releaseGateway = releaseGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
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
            long id = sprintGateway.create(sprint);
            SprintObject created = SprintSupport.requireSprint(sprintGateway, input.projectId(), id);
            output.setResult(SprintSupport.toDetailedDto(input.projectId(), created, releaseGateway, storyGateway, taskGateway));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create sprint: " + e.getMessage(), e);
        }
    }
}