package com.ezscrum.task.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.usecase.ListProjectWorkersUseCase;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetSprintUseCase;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.usecase.CheckOutTaskUseCase;
import com.ezscrum.task.application.usecase.CheckOutTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.CreateTaskUseCase;
import com.ezscrum.task.application.usecase.CreateTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.DeleteTaskUseCase;
import com.ezscrum.task.application.usecase.DeleteTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.DoneTaskUseCase;
import com.ezscrum.task.application.usecase.DoneTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCaseImpl;
import com.ezscrum.task.application.usecase.GetTaskUseCase;
import com.ezscrum.task.application.usecase.GetTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.ListTasksUseCase;
import com.ezscrum.task.application.usecase.ListTasksUseCaseImpl;
import com.ezscrum.task.application.usecase.ReopenTaskUseCase;
import com.ezscrum.task.application.usecase.ReopenTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.ResetTaskUseCase;
import com.ezscrum.task.application.usecase.ResetTaskUseCaseImpl;
import com.ezscrum.task.application.usecase.UpdateTaskUseCase;
import com.ezscrum.task.application.usecase.UpdateTaskUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class TaskUseCaseConfig {

    @Bean
    public CheckOutTaskUseCase checkOutTaskUseCase(UpdateTaskUseCase updateTaskUseCase) {
        return new CheckOutTaskUseCaseImpl(updateTaskUseCase);
    }

    @Bean
    public CreateTaskUseCase createTaskUseCase(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway,
                                               ProjectGateway projectGateway, StoryGateway storyGateway) {
        return new CreateTaskUseCaseImpl(taskGateway, accountGateway, historyGateway, projectGateway, storyGateway);
    }

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(TaskGateway taskGateway, HistoryGateway historyGateway) {
        return new DeleteTaskUseCaseImpl(taskGateway, historyGateway);
    }

    @Bean
    public DoneTaskUseCase doneTaskUseCase(UpdateTaskUseCase updateTaskUseCase) {
        return new DoneTaskUseCaseImpl(updateTaskUseCase);
    }

    @Bean
    public GetTaskBoardUseCase getTaskBoardUseCase(GetSprintUseCase getSprintUseCase,
                                                   GetCurrentSprintUseCase getCurrentSprintUseCase,
                                                   ListStoriesUseCase listStoriesUseCase,
                                                   ListProjectWorkersUseCase listProjectWorkersUseCase,
                                                   TaskGateway taskGateway,
                                                   AccountGateway accountGateway,
                                                   HistoryGateway historyGateway) {
        return new GetTaskBoardUseCaseImpl(getSprintUseCase, getCurrentSprintUseCase, listStoriesUseCase,
                listProjectWorkersUseCase, taskGateway, accountGateway, historyGateway);
    }

    @Bean
    public GetTaskUseCase getTaskUseCase(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway) {
        return new GetTaskUseCaseImpl(taskGateway, accountGateway, historyGateway);
    }

    @Bean
    public ListTasksUseCase listTasksUseCase(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway,
                                             ProjectGateway projectGateway, StoryGateway storyGateway) {
        return new ListTasksUseCaseImpl(taskGateway, accountGateway, historyGateway, projectGateway, storyGateway);
    }

    @Bean
    public ReopenTaskUseCase reopenTaskUseCase(UpdateTaskUseCase updateTaskUseCase) {
        return new ReopenTaskUseCaseImpl(updateTaskUseCase);
    }

    @Bean
    public ResetTaskUseCase resetTaskUseCase(UpdateTaskUseCase updateTaskUseCase) {
        return new ResetTaskUseCaseImpl(updateTaskUseCase);
    }

    @Bean
    public UpdateTaskUseCase updateTaskUseCase(TaskGateway taskGateway, AccountGateway accountGateway,
                                               HistoryGateway historyGateway, StoryGateway storyGateway) {
        return new UpdateTaskUseCaseImpl(taskGateway, accountGateway, historyGateway, storyGateway);
    }
}