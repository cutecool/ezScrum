package com.ezscrum.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.domain.enums.TaskStatus;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.application.service.TaskService;
import com.ezscrum.application.service.TaskService.TaskDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
@Tag(name = "Tasks", description = "Task CRUD, workflow transitions (checkout/done/reopen/reset), and partner assignment")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    public record CreateTaskRequest(
            Long storyId,
            @NotBlank(message = "name is required") String name,
            Double estimate,
            String notes,
            Long handlerId,
            List<Long> partnerIds
    ) {
    }

    public record UpdateTaskRequest(
            String name,
            Long handlerId,
            Double estimate,
            Double remains,
            Double actual,
            TaskStatus status,
            String notes,
            Long storyId,
            Boolean updateStory,
            List<Long> partnerIds
    ) {
    }

    public record CheckOutTaskRequest(
            @Positive(message = "handlerId must be positive") long handlerId,
            List<Long> partnerIds,
            String notes
    ) {
    }

    public record DoneTaskRequest(Double actual, String notes) {
    }

    public record ReopenTaskRequest(Double remains, String notes) {
    }

    public record ResetTaskRequest(String notes) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "List tasks by storyId or unassigned tasks (unassignedOnly=true)")
    public List<TaskDto> listTasks(@PathVariable long projectId,
                                   @RequestParam(required = false) Long storyId,
                                   @RequestParam(required = false) Boolean unassignedOnly) {
        return taskService.listTasks(projectId, storyId, unassignedOnly);
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Get task details with resolved handler/partner usernames and effective remains")
    public TaskDto getTask(@PathVariable long projectId, @PathVariable long taskId) {
        return taskService.getTask(projectId, taskId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Create a new task")
    public ResponseEntity<TaskDto> createTask(@PathVariable long projectId,
                                              @Valid @RequestBody CreateTaskRequest req,
                                              @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        TaskDto created = taskService.createTask(
                projectId, req.storyId(), req.name(), req.estimate(),
                req.notes(), req.handlerId(), req.partnerIds(), principal.getAccountId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Update a task and record change history")
    public TaskDto updateTask(@PathVariable long projectId,
                              @PathVariable long taskId,
                              @Valid @RequestBody UpdateTaskRequest req,
                              @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        boolean updateStory = Boolean.TRUE.equals(req.updateStory()) || req.storyId() != null;
        return taskService.updateTask(
                projectId, taskId, req.name(), req.handlerId(),
                req.estimate(), req.remains(), req.actual(),
                req.status(), req.notes(), req.storyId(), updateStory,
                req.partnerIds(), principal.getAccountId());
    }

    @PostMapping("/{taskId}/checkout")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Check out a task on the TaskBoard")
    public TaskDto checkOutTask(@PathVariable long projectId,
                                @PathVariable long taskId,
                                @Valid @RequestBody CheckOutTaskRequest req,
                                @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return taskService.checkOutTask(
                projectId, taskId, req.handlerId(), req.partnerIds(), req.notes(), principal.getAccountId());
    }

    @PostMapping("/{taskId}/done")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Mark a task as Done (sets remains to 0)")
    public TaskDto doneTask(@PathVariable long projectId,
                            @PathVariable long taskId,
                            @RequestBody(required = false) DoneTaskRequest req,
                            @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return taskService.doneTask(
                projectId, taskId,
                req != null ? req.actual() : null,
                req != null ? req.notes() : null,
                principal.getAccountId());
    }

    @PostMapping("/{taskId}/reopen")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Reopen a Done task back to Checked Out")
    public TaskDto reopenTask(@PathVariable long projectId,
                              @PathVariable long taskId,
                              @RequestBody(required = false) ReopenTaskRequest req,
                              @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return taskService.reopenTask(
                projectId, taskId,
                req != null ? req.remains() : null,
                req != null ? req.notes() : null,
                principal.getAccountId());
    }

    @PostMapping("/{taskId}/reset")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Reset a Checked Out task back to Not Checked Out")
    public TaskDto resetTask(@PathVariable long projectId,
                             @PathVariable long taskId,
                             @RequestBody(required = false) ResetTaskRequest req,
                             @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return taskService.resetTask(
                projectId, taskId,
                req != null ? req.notes() : null,
                principal.getAccountId());
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(@PathVariable long projectId, @PathVariable long taskId) {
        taskService.deleteTask(projectId, taskId);
        return ResponseEntity.noContent().build();
    }
}
