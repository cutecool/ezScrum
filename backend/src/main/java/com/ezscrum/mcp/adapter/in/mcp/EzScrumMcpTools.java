package com.ezscrum.mcp.adapter.in.mcp;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.ezscrum.history.application.dto.HistoryDto;
import com.ezscrum.history.application.usecase.GetIssueHistoriesUseCase;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.infrastructure.security.ProjectPermissionEvaluator;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.application.usecase.ListVisibleProjectsUseCase;
import com.ezscrum.report.application.dto.BurndownReportDto;
import com.ezscrum.report.application.usecase.GetBurndownReportUseCase;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.application.usecase.CreateRetrospectiveUseCase;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.usecase.CreateStoryUseCase;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.usecase.CheckOutTaskUseCase;
import com.ezscrum.task.application.usecase.CreateTaskUseCase;
import com.ezscrum.task.application.usecase.DoneTaskUseCase;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase;
import com.ezscrum.task.application.usecase.UpdateTaskUseCase;

/**
 * Spring AI MCP Server Tools adapter reusing P4 UseCases, Spring Security, and History auditing.
 */
@Component
public class EzScrumMcpTools {

    @Autowired
    private ProjectPermissionEvaluator ezAuth;

    @Autowired
    private ListVisibleProjectsUseCase listVisibleProjectsUseCase;

    @Autowired
    private GetCurrentSprintUseCase getCurrentSprintUseCase;

    @Autowired
    private ListStoriesUseCase listStoriesUseCase;

    @Autowired
    private GetTaskBoardUseCase getTaskBoardUseCase;

    @Autowired
    private GetBurndownReportUseCase getBurndownReportUseCase;

    @Autowired
    private GetIssueHistoriesUseCase getIssueHistoriesUseCase;

    @Autowired
    private CreateStoryUseCase createStoryUseCase;

    @Autowired
    private CreateTaskUseCase createTaskUseCase;

    @Autowired
    private CheckOutTaskUseCase checkOutTaskUseCase;

    @Autowired
    private UpdateTaskUseCase updateTaskUseCase;

    @Autowired
    private DoneTaskUseCase doneTaskUseCase;

    @Autowired
    private CreateRetrospectiveUseCase createRetrospectiveUseCase;

    // Concise projections to keep AI context lean
    public record ProjectSummary(long id, String name, String comment, String manager) {
    }

    public record StorySummary(long id, long storyId, Long sprintId, String name, String status,
                               int estimate, int importance, int value, List<String> tags) {
    }

    public record TaskSummary(long id, long taskId, Long storyId, String name, String status,
                              String handlerName, double estimate, double remains, double actual) {
    }

    public record TaskBoardStoryRow(long storyId, long storyViewId, String storyName, int estimate,
                                    List<TaskSummary> notCheckedOut,
                                    List<TaskSummary> checkedOut,
                                    List<TaskSummary> done) {
    }

    public record TaskBoardSummary(long sprintId, long sprintViewId, String goal,
                                   String startDate, String endDate, List<TaskBoardStoryRow> rows) {
    }

    public record HistoryEntry(long id, String type, String description, long createTime) {
    }

    // ==================== Read-Only Tools ====================

    @McpTool(name = "list_projects", description = "List all ezScrum projects visible to the authenticated user.")
    public List<ProjectSummary> listProjects() throws UsecaseException {
        EzScrumUserPrincipal principal = ezAuth.requireCurrentPrincipal();
        ResultOutput<List<ProjectDto>> output = new ResultOutput<>();
        listVisibleProjectsUseCase.execute(
                new ListVisibleProjectsUseCase.Input(principal.isSystemAdmin(), principal.getProjectPermissions().keySet()),
                output);
        return output.getResult().stream()
                .map(p -> new ProjectSummary(p.id(), p.name(), p.comment(), p.manager()))
                .toList();
    }

    @McpTool(name = "get_current_sprint", description = "Get the current active sprint (or latest sprint) with story/task metrics for a project.")
    public SprintDto getCurrentSprint(
            @McpToolParam(description = "Project database ID") long projectId) throws UsecaseException {
        requireProjectAccess(projectId);
        ResultOutput<SprintDto> output = new ResultOutput<>();
        getCurrentSprintUseCase.execute(new GetCurrentSprintUseCase.Input(projectId), output);
        return output.getResult();
    }

    @McpTool(name = "search_stories", description = "Search or list stories in a project, optionally filtered by sprintId, unassignedOnly, or keyword.")
    public List<StorySummary> searchStories(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Optional Sprint database ID to filter by", required = false) Long sprintId,
            @McpToolParam(description = "Optional keyword matching story name or notes (case-insensitive)", required = false) String keyword,
            @McpToolParam(description = "If true, return only stories not assigned to any sprint", required = false) Boolean unassignedOnly)
            throws UsecaseException {
        requirePermission(projectId, "productBacklog");
        ResultOutput<List<StoryDto>> output = new ResultOutput<>();
        listStoriesUseCase.execute(new ListStoriesUseCase.Input(projectId, sprintId, unassignedOnly), output);
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim().toLowerCase() : null;
        return output.getResult().stream()
                .filter(s -> kw == null
                        || (s.name() != null && s.name().toLowerCase().contains(kw))
                        || (s.notes() != null && s.notes().toLowerCase().contains(kw)))
                .map(s -> new StorySummary(
                        s.id(), s.storyId(), s.sprintId(), s.name(), s.statusLabel(),
                        s.estimate(), s.importance(), s.value(),
                        s.tags().stream().map(t -> t.name()).toList()))
                .toList();
    }

    @McpTool(name = "get_taskboard", description = "Get the Sprint TaskBoard (Not Checked Out, Checked Out, Done columns) for a project.")
    public TaskBoardSummary getTaskBoard(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Optional Sprint database ID (defaults to current/latest sprint)", required = false) Long sprintId,
            @McpToolParam(description = "Optional handler account ID to filter tasks", required = false) Long handlerId)
            throws UsecaseException {
        requirePermission(projectId, "taskBoard");
        ResultOutput<GetTaskBoardUseCase.TaskBoardResponse> output = new ResultOutput<>();
        getTaskBoardUseCase.execute(new GetTaskBoardUseCase.Input(projectId, sprintId, handlerId), output);
        GetTaskBoardUseCase.TaskBoardResponse board = output.getResult();
        List<TaskBoardStoryRow> rows = board.rows().stream()
                .map(r -> new TaskBoardStoryRow(
                        r.story().id(), r.story().storyId(), r.story().name(), r.story().estimate(),
                        r.notCheckedOut().stream().map(EzScrumMcpTools::toTaskSummary).toList(),
                        r.checkedOut().stream().map(EzScrumMcpTools::toTaskSummary).toList(),
                        r.done().stream().map(EzScrumMcpTools::toTaskSummary).toList()))
                .toList();
        return new TaskBoardSummary(
                board.sprint().id(), board.sprint().sprintId(), board.sprint().goal(),
                board.sprint().startDate(), board.sprint().endDate(), rows);
    }

    @McpTool(name = "get_burndown_data", description = "Get Sprint Burndown chart data points (ideal vs real) for stories or tasks.")
    public BurndownReportDto getBurndownData(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Optional Sprint database ID (defaults to current/latest sprint)", required = false) Long sprintId,
            @McpToolParam(description = "Burndown type: 'story' or 'task' (default: 'story')", required = false) String type)
            throws UsecaseException {
        requirePermission(projectId, "report");
        ResultOutput<BurndownReportDto> output = new ResultOutput<>();
        getBurndownReportUseCase.execute(new GetBurndownReportUseCase.Input(projectId, sprintId, type), output);
        return output.getResult();
    }

    @McpTool(name = "get_issue_history", description = "Get formatted audit history entries for a Story or Task.")
    public List<HistoryEntry> getIssueHistory(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Issue type: 'STORY' or 'TASK'") String issueType,
            @McpToolParam(description = "Story or Task database ID") long issueId) throws UsecaseException {
        requireProjectAccess(projectId);
        IssueType parsedType = IssueType.valueOf(issueType.trim().toUpperCase());
        ResultOutput<List<HistoryDto>> output = new ResultOutput<>();
        getIssueHistoriesUseCase.execute(new GetIssueHistoriesUseCase.Input(projectId, parsedType, issueId), output);
        return output.getResult().stream()
                .map(h -> new HistoryEntry(h.id(), h.historyTypeLabel(), h.description(), h.createTime()))
                .toList();
    }

    // ==================== Write Tools (require read-write scope) ====================

    @McpTool(name = "create_story", description = "Create a new Story in the project's Product Backlog (requires read-write scope).")
    public StorySummary createStory(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Story title/name") String name,
            @McpToolParam(description = "Story point estimation", required = false) Integer estimate,
            @McpToolParam(description = "Importance score", required = false) Integer importance,
            @McpToolParam(description = "Business value score", required = false) Integer value,
            @McpToolParam(description = "Story notes/description", required = false) String notes,
            @McpToolParam(description = "How to demo criteria", required = false) String howToDemo,
            @McpToolParam(description = "Optional Sprint database ID", required = false) Long sprintId)
            throws UsecaseException {
        requireWriteScope();
        requirePermission(projectId, "productBacklog");
        EzScrumUserPrincipal principal = ezAuth.requireCurrentPrincipal();
        ResultOutput<StoryDto> output = new ResultOutput<>();
        createStoryUseCase.execute(new CreateStoryUseCase.Input(
                projectId, name, estimate, importance, value, notes, howToDemo, sprintId, null, principal.getAccountId()),
                output);
        StoryDto s = output.getResult();
        return new StorySummary(s.id(), s.storyId(), s.sprintId(), s.name(), s.statusLabel(),
                s.estimate(), s.importance(), s.value(), s.tags().stream().map(t -> t.name()).toList());
    }

    @McpTool(name = "create_task", description = "Create a new Task under a Story (or unassigned) in a project (requires read-write scope).")
    public TaskSummary createTask(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Task title/name") String name,
            @McpToolParam(description = "Optional parent Story database ID", required = false) Long storyId,
            @McpToolParam(description = "Estimated hours", required = false) Double estimate,
            @McpToolParam(description = "Task notes", required = false) String notes) throws UsecaseException {
        requireWriteScope();
        requirePermission(projectId, "sprintBacklog");
        EzScrumUserPrincipal principal = ezAuth.requireCurrentPrincipal();
        ResultOutput<TaskDto> output = new ResultOutput<>();
        createTaskUseCase.execute(new CreateTaskUseCase.Input(
                projectId, storyId, name, estimate, notes, null, null, principal.getAccountId()), output);
        return toTaskSummary(output.getResult());
    }

    @McpTool(name = "checkout_task", description = "Check out a Task to a handler (defaults to the authenticated user) (requires read-write scope).")
    public TaskSummary checkoutTask(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Task database ID") long taskId,
            @McpToolParam(description = "Optional handler account ID (defaults to current user)", required = false) Long handlerId,
            @McpToolParam(description = "Optional checkout notes", required = false) String notes) throws UsecaseException {
        requireWriteScope();
        requirePermission(projectId, "taskBoard");
        EzScrumUserPrincipal principal = ezAuth.requireCurrentPrincipal();
        long resolvedHandler = (handlerId != null && handlerId > 0) ? handlerId : principal.getAccountId();
        ResultOutput<TaskDto> output = new ResultOutput<>();
        checkOutTaskUseCase.execute(new CheckOutTaskUseCase.Input(
                projectId, taskId, resolvedHandler, null, notes, principal.getAccountId()), output);
        return toTaskSummary(output.getResult());
    }

    @McpTool(name = "update_task_remains", description = "Update remaining hours of a Task, optionally marking it DONE when remains is 0 (requires read-write scope).")
    public TaskSummary updateTaskRemains(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Task database ID") long taskId,
            @McpToolParam(description = "New remaining hours (>= 0)") double remains,
            @McpToolParam(description = "If true and remains == 0, mark task DONE", required = false) Boolean markDone,
            @McpToolParam(description = "Optional actual hours spent (used when marking DONE)", required = false) Double actual,
            @McpToolParam(description = "Optional progress notes", required = false) String notes) throws UsecaseException {
        requireWriteScope();
        requirePermission(projectId, "taskBoard");
        EzScrumUserPrincipal principal = ezAuth.requireCurrentPrincipal();
        ResultOutput<TaskDto> output = new ResultOutput<>();
        if (Boolean.TRUE.equals(markDone) && remains <= 0.0) {
            doneTaskUseCase.execute(new DoneTaskUseCase.Input(
                    projectId, taskId, actual, notes, principal.getAccountId()), output);
        } else {
            updateTaskUseCase.execute(new UpdateTaskUseCase.Input(
                    projectId, taskId, null, null, null, remains, actual, null, notes, null, false, null,
                    principal.getAccountId()), output);
        }
        return toTaskSummary(output.getResult());
    }

    @McpTool(name = "add_retrospective", description = "Add a Good or Improvement Retrospective item for a sprint (requires read-write scope).")
    public RetrospectiveDto addRetrospective(
            @McpToolParam(description = "Project database ID") long projectId,
            @McpToolParam(description = "Sprint database ID") long sprintId,
            @McpToolParam(description = "Retrospective item title") String name,
            @McpToolParam(description = "Type: 'Good' or 'Improvement' (default: 'Good')", required = false) String type,
            @McpToolParam(description = "Detailed description", required = false) String description)
            throws UsecaseException {
        requireWriteScope();
        requirePermission(projectId, "retrospective");
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        createRetrospectiveUseCase.execute(new CreateRetrospectiveUseCase.Input(
                projectId, sprintId, name, description, type, "new"), output);
        return output.getResult();
    }

    // ==================== Authorization & Mapping Helpers ====================

    private void requireWriteScope() {
        if (!ezAuth.canWrite()) {
            throw new AccessDeniedException("Read-only PAT cannot execute write MCP tools");
        }
    }

    private void requireProjectAccess(long projectId) {
        if (!ezAuth.canAccessProject(projectId)) {
            throw new AccessDeniedException("Access denied for project: " + projectId);
        }
    }

    private void requirePermission(long projectId, String permission) {
        if (!ezAuth.hasProjectPermission(projectId, permission)) {
            throw new AccessDeniedException("Missing permission '" + permission + "' for project: " + projectId);
        }
    }

    private static TaskSummary toTaskSummary(TaskDto t) {
        return new TaskSummary(
                t.id(), t.taskId(), t.storyId(), t.name(),
                t.status() != null ? t.status().name() : "UNCHECK",
                t.handlerName(), t.estimate(), t.remains(), t.actual());
    }
}