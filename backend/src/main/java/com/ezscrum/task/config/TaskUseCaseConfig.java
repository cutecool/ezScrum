package com.ezscrum.task.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.usecase.ListProjectWorkersUseCase;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetSprintUseCase;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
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
    public CreateTaskUseCase createTaskUseCase(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao,
                                               ProjectDao projectDao, StoryDao storyDao) {
        return new CreateTaskUseCaseImpl(taskDao, accountDao, historyDao, projectDao, storyDao);
    }

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(TaskDao taskDao, HistoryDao historyDao) {
        return new DeleteTaskUseCaseImpl(taskDao, historyDao);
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
                                                   TaskDao taskDao,
                                                   AccountDao accountDao,
                                                   HistoryDao historyDao) {
        return new GetTaskBoardUseCaseImpl(getSprintUseCase, getCurrentSprintUseCase, listStoriesUseCase,
                listProjectWorkersUseCase, taskDao, accountDao, historyDao);
    }

    @Bean
    public GetTaskUseCase getTaskUseCase(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao) {
        return new GetTaskUseCaseImpl(taskDao, accountDao, historyDao);
    }

    @Bean
    public ListTasksUseCase listTasksUseCase(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao,
                                             ProjectDao projectDao, StoryDao storyDao) {
        return new ListTasksUseCaseImpl(taskDao, accountDao, historyDao, projectDao, storyDao);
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
    public UpdateTaskUseCase updateTaskUseCase(TaskDao taskDao, AccountDao accountDao,
                                               HistoryDao historyDao, StoryDao storyDao) {
        return new UpdateTaskUseCaseImpl(taskDao, accountDao, historyDao, storyDao);
    }
}