package com.ezscrum.task.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.service.TaskService;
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
    public CheckOutTaskUseCase checkOutTaskUseCase(TaskService taskService) {
        return new CheckOutTaskUseCaseImpl(taskService);
    }

    @Bean
    public CreateTaskUseCase createTaskUseCase(TaskService taskService) {
        return new CreateTaskUseCaseImpl(taskService);
    }

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(TaskService taskService) {
        return new DeleteTaskUseCaseImpl(taskService);
    }

    @Bean
    public DoneTaskUseCase doneTaskUseCase(TaskService taskService) {
        return new DoneTaskUseCaseImpl(taskService);
    }

    @Bean
    public GetTaskBoardUseCase getTaskBoardUseCase(SprintService sprintService,
                                                   StoryService storyService,
                                                   TaskService taskService,
                                                   TaskDao taskDao,
                                                   ProjectService projectService) {
        return new GetTaskBoardUseCaseImpl(sprintService, storyService, taskService, taskDao, projectService);
    }

    @Bean
    public GetTaskUseCase getTaskUseCase(TaskService taskService) {
        return new GetTaskUseCaseImpl(taskService);
    }

    @Bean
    public ListTasksUseCase listTasksUseCase(TaskService taskService) {
        return new ListTasksUseCaseImpl(taskService);
    }

    @Bean
    public ReopenTaskUseCase reopenTaskUseCase(TaskService taskService) {
        return new ReopenTaskUseCaseImpl(taskService);
    }

    @Bean
    public ResetTaskUseCase resetTaskUseCase(TaskService taskService) {
        return new ResetTaskUseCaseImpl(taskService);
    }

    @Bean
    public UpdateTaskUseCase updateTaskUseCase(TaskService taskService) {
        return new UpdateTaskUseCaseImpl(taskService);
    }
}