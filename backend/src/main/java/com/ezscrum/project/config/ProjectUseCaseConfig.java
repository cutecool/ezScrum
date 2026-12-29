package com.ezscrum.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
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
    public AddProjectMemberUseCase addProjectMemberUseCase(ProjectGateway projectGateway, AccountGateway accountGateway) {
        return new AddProjectMemberUseCaseImpl(projectGateway, accountGateway);
    }

    @Bean
    public CreateProjectUseCase createProjectUseCase(ProjectGateway projectGateway) {
        return new CreateProjectUseCaseImpl(projectGateway);
    }

    @Bean
    public DeleteProjectUseCase deleteProjectUseCase(ProjectGateway projectGateway) {
        return new DeleteProjectUseCaseImpl(projectGateway);
    }

    @Bean
    public GetProjectUseCase getProjectUseCase(ProjectGateway projectGateway) {
        return new GetProjectUseCaseImpl(projectGateway);
    }

    @Bean
    public ListAvailableAccountsUseCase listAvailableAccountsUseCase(ProjectGateway projectGateway, AccountGateway accountGateway) {
        return new ListAvailableAccountsUseCaseImpl(projectGateway, accountGateway);
    }

    @Bean
    public ListProjectMembersUseCase listProjectMembersUseCase(ProjectGateway projectGateway, AccountGateway accountGateway) {
        return new ListProjectMembersUseCaseImpl(projectGateway, accountGateway);
    }

    @Bean
    public ListProjectWorkersUseCase listProjectWorkersUseCase(ProjectGateway projectGateway, AccountGateway accountGateway) {
        return new ListProjectWorkersUseCaseImpl(projectGateway, accountGateway);
    }

    @Bean
    public ListScrumRolesUseCase listScrumRolesUseCase(ProjectGateway projectGateway) {
        return new ListScrumRolesUseCaseImpl(projectGateway);
    }

    @Bean
    public ListVisibleProjectsUseCase listVisibleProjectsUseCase(ProjectGateway projectGateway) {
        return new ListVisibleProjectsUseCaseImpl(projectGateway);
    }

    @Bean
    public RemoveProjectMemberUseCase removeProjectMemberUseCase(ProjectGateway projectGateway, AccountGateway accountGateway) {
        return new RemoveProjectMemberUseCaseImpl(projectGateway, accountGateway);
    }

    @Bean
    public UpdateProjectUseCase updateProjectUseCase(ProjectGateway projectGateway) {
        return new UpdateProjectUseCaseImpl(projectGateway);
    }

    @Bean
    public UpdateScrumRoleUseCase updateScrumRoleUseCase(ProjectGateway projectGateway) {
        return new UpdateScrumRoleUseCaseImpl(projectGateway);
    }
}