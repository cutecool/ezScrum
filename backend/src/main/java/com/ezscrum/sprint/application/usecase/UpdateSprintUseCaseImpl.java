package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;

public class UpdateSprintUseCaseImpl implements UpdateSprintUseCase {

    private final SprintGateway sprintGateway;
    private final ReleaseGateway releaseGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;

    public UpdateSprintUseCaseImpl(SprintGateway sprintGateway, ReleaseGateway releaseGateway, StoryGateway storyGateway, TaskGateway taskGateway) {
        this.sprintGateway = sprintGateway;
        this.releaseGateway = releaseGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        SprintObject existing = SprintSupport.requireSprint(sprintGateway, input.projectId(), input.sprintId());
        if (input.goal() != null) {
            existing.setGoal(input.goal().trim());
        }
        if (input.interval() != null) {
            existing.setInterval(input.interval());
        }
        if (input.members() != null) {
            existing.setMembers(input.members());
        }
        if (input.availableHours() != null) {
            existing.setAvailableHours(input.availableHours());
        }
        if (input.focusFactor() != null) {
            existing.setFocusFactor(input.focusFactor());
        }
        if (input.startDate() != null && !input.startDate().isBlank()) {
            existing.setStartDate(SprintSupport.parseDateOrDefault(input.startDate(), existing.getStartDate()));
        }
        if (input.endDate() != null && !input.endDate().isBlank()) {
            existing.setEndDate(SprintSupport.parseDateOrDefault(input.endDate(), existing.getEndDate()));
        }
        if (input.demoDate() != null && !input.demoDate().isBlank()) {
            existing.setDemoDate(SprintSupport.parseDateOrDefault(input.demoDate(), existing.getDemoDate()));
        }
        if (input.demoPlace() != null) {
            existing.setDemoPlace(input.demoPlace().trim());
        }
        if (input.dailyInfo() != null) {
            existing.setDailyInfo(input.dailyInfo().trim());
        }
        sprintGateway.update(existing);
        SprintObject updated = SprintSupport.requireSprint(sprintGateway, input.projectId(), input.sprintId());
        output.setResult(SprintSupport.toDetailedDto(input.projectId(), updated, releaseGateway, storyGateway, taskGateway));
    }
}