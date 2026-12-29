package com.ezscrum.mcp.adapter.in.mcp;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.ezscrum.infrastructure.security.ProjectPermissionEvaluator;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.application.usecase.GetProjectUseCase;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;

import tools.jackson.databind.ObjectMapper;

/**
 * Spring AI MCP Server read-only Resources exposing project and current sprint context.
 */
@Component
public class EzScrumMcpResources {

    @Autowired
    private ProjectPermissionEvaluator ezAuth;

    @Autowired
    private GetProjectUseCase getProjectUseCase;

    @Autowired
    private GetCurrentSprintUseCase getCurrentSprintUseCase;

    @Autowired
    private ObjectMapper objectMapper;

    public record ProjectSummaryResource(ProjectDto project, SprintDto currentSprint) {
    }

    @McpResource(
            uri = "ezscrum://projects/{projectId}/summary",
            name = "project_summary",
            description = "Project overview and current/latest sprint summary in JSON format.",
            mimeType = "application/json")
    public String getProjectSummary(String projectId) throws UsecaseException {
        long pid = Long.parseLong(projectId.trim());
        if (!ezAuth.canAccessProject(pid)) {
            throw new AccessDeniedException("Access denied for project: " + pid);
        }
        ResultOutput<ProjectDto> projectOut = new ResultOutput<>();
        getProjectUseCase.execute(new GetProjectUseCase.Input(pid), projectOut);

        SprintDto sprint = null;
        try {
            ResultOutput<SprintDto> sprintOut = new ResultOutput<>();
            getCurrentSprintUseCase.execute(new GetCurrentSprintUseCase.Input(pid), sprintOut);
            sprint = sprintOut.getResult();
        } catch (RuntimeException ignored) {
            // Project may not have any sprints yet
        }
        return objectMapper.writeValueAsString(new ProjectSummaryResource(projectOut.getResult(), sprint));
    }

    @McpResource(
            uri = "ezscrum://projects/{projectId}/sprints/current",
            name = "current_sprint",
            description = "Current active or latest sprint details and metrics in JSON format.",
            mimeType = "application/json")
    public String getCurrentSprintResource(String projectId) throws UsecaseException {
        long pid = Long.parseLong(projectId.trim());
        if (!ezAuth.canAccessProject(pid)) {
            throw new AccessDeniedException("Access denied for project: " + pid);
        }
        ResultOutput<SprintDto> sprintOut = new ResultOutput<>();
        getCurrentSprintUseCase.execute(new GetCurrentSprintUseCase.Input(pid), sprintOut);
        return objectMapper.writeValueAsString(sprintOut.getResult());
    }
}