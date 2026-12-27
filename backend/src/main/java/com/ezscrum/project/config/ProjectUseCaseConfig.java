package com.ezscrum.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.application.service.ProjectService;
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
    public AddProjectMemberUseCase addProjectMemberUseCase(ProjectService projectService) {
        return new AddProjectMemberUseCaseImpl(projectService);
    }

    @Bean
    public CreateProjectUseCase createProjectUseCase(ProjectService projectService) {
        return new CreateProjectUseCaseImpl(projectService);
    }

    @Bean
    public DeleteProjectUseCase deleteProjectUseCase(ProjectService projectService) {
        return new DeleteProjectUseCaseImpl(projectService);
    }

    @Bean
    public GetProjectUseCase getProjectUseCase(ProjectService projectService) {
        return new GetProjectUseCaseImpl(projectService);
    }

    @Bean
    public ListAvailableAccountsUseCase listAvailableAccountsUseCase(ProjectService projectService) {
        return new ListAvailableAccountsUseCaseImpl(projectService);
    }

    @Bean
    public ListProjectMembersUseCase listProjectMembersUseCase(ProjectService projectService) {
        return new ListProjectMembersUseCaseImpl(projectService);
    }

    @Bean
    public ListProjectWorkersUseCase listProjectWorkersUseCase(ProjectService projectService) {
        return new ListProjectWorkersUseCaseImpl(projectService);
    }

    @Bean
    public ListScrumRolesUseCase listScrumRolesUseCase(ProjectService projectService) {
        return new ListScrumRolesUseCaseImpl(projectService);
    }

    @Bean
    public ListVisibleProjectsUseCase listVisibleProjectsUseCase(ProjectService projectService) {
        return new ListVisibleProjectsUseCaseImpl(projectService);
    }

    @Bean
    public RemoveProjectMemberUseCase removeProjectMemberUseCase(ProjectService projectService) {
        return new RemoveProjectMemberUseCaseImpl(projectService);
    }

    @Bean
    public UpdateProjectUseCase updateProjectUseCase(ProjectService projectService) {
        return new UpdateProjectUseCaseImpl(projectService);
    }

    @Bean
    public UpdateScrumRoleUseCase updateScrumRoleUseCase(ProjectService projectService) {
        return new UpdateScrumRoleUseCaseImpl(projectService);
    }
}