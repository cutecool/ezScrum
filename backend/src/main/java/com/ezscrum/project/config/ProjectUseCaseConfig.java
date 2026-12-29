package com.ezscrum.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.usecase.AddProjectMemberUseCase;
import com.ezscrum.project.application.usecase.AddProjectMemberUseCaseImpl;
import com.ezscrum.project.application.usecase.CreateProjectUseCase;
import com.ezscrum.project.application.usecase.CreateProjectUseCaseImpl;
import com.ezscrum.project.application.usecase.DeleteProjectUseCase;
import com.ezscrum.project.application.usecase.DeleteProjectUseCaseImpl;
import com.ezscrum.project.application.usecase.GetProjectUseCase;
import com.ezscrum.project.application.usecase.GetProjectUseCaseImpl;
import com.ezscrum.project.application.usecase.ListAvailableAccountsUseCase;
import com.ezscrum.project.application.usecase.ListAvailableAccountsUseCaseImpl;
import com.ezscrum.project.application.usecase.ListProjectMembersUseCase;
import com.ezscrum.project.application.usecase.ListProjectMembersUseCaseImpl;
import com.ezscrum.project.application.usecase.ListProjectWorkersUseCase;
import com.ezscrum.project.application.usecase.ListProjectWorkersUseCaseImpl;
import com.ezscrum.project.application.usecase.ListScrumRolesUseCase;
import com.ezscrum.project.application.usecase.ListScrumRolesUseCaseImpl;
import com.ezscrum.project.application.usecase.ListVisibleProjectsUseCase;
import com.ezscrum.project.application.usecase.ListVisibleProjectsUseCaseImpl;
import com.ezscrum.project.application.usecase.RemoveProjectMemberUseCase;
import com.ezscrum.project.application.usecase.RemoveProjectMemberUseCaseImpl;
import com.ezscrum.project.application.usecase.UpdateProjectUseCase;
import com.ezscrum.project.application.usecase.UpdateProjectUseCaseImpl;
import com.ezscrum.project.application.usecase.UpdateScrumRoleUseCase;
import com.ezscrum.project.application.usecase.UpdateScrumRoleUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class ProjectUseCaseConfig {

    @Bean
    public AddProjectMemberUseCase addProjectMemberUseCase(ProjectDao projectDao, AccountDao accountDao) {
        return new AddProjectMemberUseCaseImpl(projectDao, accountDao);
    }

    @Bean
    public CreateProjectUseCase createProjectUseCase(ProjectDao projectDao) {
        return new CreateProjectUseCaseImpl(projectDao);
    }

    @Bean
    public DeleteProjectUseCase deleteProjectUseCase(ProjectDao projectDao) {
        return new DeleteProjectUseCaseImpl(projectDao);
    }

    @Bean
    public GetProjectUseCase getProjectUseCase(ProjectDao projectDao) {
        return new GetProjectUseCaseImpl(projectDao);
    }

    @Bean
    public ListAvailableAccountsUseCase listAvailableAccountsUseCase(ProjectDao projectDao, AccountDao accountDao) {
        return new ListAvailableAccountsUseCaseImpl(projectDao, accountDao);
    }

    @Bean
    public ListProjectMembersUseCase listProjectMembersUseCase(ProjectDao projectDao, AccountDao accountDao) {
        return new ListProjectMembersUseCaseImpl(projectDao, accountDao);
    }

    @Bean
    public ListProjectWorkersUseCase listProjectWorkersUseCase(ProjectDao projectDao, AccountDao accountDao) {
        return new ListProjectWorkersUseCaseImpl(projectDao, accountDao);
    }

    @Bean
    public ListScrumRolesUseCase listScrumRolesUseCase(ProjectDao projectDao) {
        return new ListScrumRolesUseCaseImpl(projectDao);
    }

    @Bean
    public ListVisibleProjectsUseCase listVisibleProjectsUseCase(ProjectDao projectDao) {
        return new ListVisibleProjectsUseCaseImpl(projectDao);
    }

    @Bean
    public RemoveProjectMemberUseCase removeProjectMemberUseCase(ProjectDao projectDao, AccountDao accountDao) {
        return new RemoveProjectMemberUseCaseImpl(projectDao, accountDao);
    }

    @Bean
    public UpdateProjectUseCase updateProjectUseCase(ProjectDao projectDao) {
        return new UpdateProjectUseCaseImpl(projectDao);
    }

    @Bean
    public UpdateScrumRoleUseCase updateScrumRoleUseCase(ProjectDao projectDao) {
        return new UpdateScrumRoleUseCaseImpl(projectDao);
    }
}