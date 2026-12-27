package com.ezscrum.task.adapter.in.web;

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

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.application.usecase.CheckOutTaskUseCase;
import com.ezscrum.task.application.usecase.CreateTaskUseCase;
import com.ezscrum.task.application.usecase.DeleteTaskUseCase;
import com.ezscrum.task.application.usecase.DoneTaskUseCase;
import com.ezscrum.task.application.usecase.GetTaskUseCase;
import com.ezscrum.task.application.usecase.ListTasksUseCase;
import com.ezscrum.task.application.usecase.ReopenTaskUseCase;
import com.ezscrum.task.application.usecase.ResetTaskUseCase;
import com.ezscrum.task.application.usecase.UpdateTaskUseCase;
import com.ezscrum.task.domain.enums.TaskStatus;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tasks")
@Tag(name = "Tasks", description = "Task CRUD, workflow transitions (checkout/done/reopen/reset), and partner assignment")
public class TaskController {

    private final ListTasksUseCase listTasksUseCase;
    private final GetTaskUseCase getTaskUseCase;
    private final CreateTaskUseCase createTaskUseCase;
    private final UpdateTaskUseCase updateTaskUseCase;
    private final CheckOutTaskUseCase checkOutTaskUseCase;
    private final DoneTaskUseCase doneTaskUseCase;
    private final ReopenTaskUseCase reopenTaskUseCase;
    private final ResetTaskUseCase resetTaskUseCase;
    private final DeleteTaskUseCase deleteTaskUseCase;

    public TaskController(ListTasksUseCase listTasksUseCase, GetTaskUseCase getTaskUseCase,
                          CreateTaskUseCase createTaskUseCase, UpdateTaskUseCase updateTaskUseCase,
                          CheckOutTaskUseCase checkOutTaskUseCase, DoneTaskUseCase doneTaskUseCase,
                          ReopenTaskUseCase reopenTaskUseCase, ResetTaskUseCase resetTaskUseCase,
                          DeleteTaskUseCase deleteTaskUseCase) {
        this.listTasksUseCase = listTasksUseCase;
        this.getTaskUseCase = getTaskUseCase;
        this.createTaskUseCase = createTaskUseCase;
        this.updateTaskUseCase = updateTaskUseCase;
        this.checkOutTaskUseCase = checkOutTaskUseCase;
        this.doneTaskUseCase = doneTaskUseCase;
        this.reopenTaskUseCase = reopenTaskUseCase;
        this.resetTaskUseCase = resetTaskUseCase;
        this.deleteTaskUseCase = deleteTaskUseCase;
    }

    public record CreateTaskRequest(Long storyId, @NotBlank(message = "name is required") String name, Double estimate, String notes, Long handlerId, List<Long> partnerIds) {}
    public record UpdateTaskRequest(String name, Long handlerId, Double estimate, Double remains, Double actual, TaskStatus status, String notes, Long storyId, Boolean updateStory, List<Long> partnerIds) {}
    public record CheckOutTaskRequest(@Positive(message = "handlerId must be positive") long handlerId, List<Long> partnerIds, String notes) {}
    public record DoneTaskRequest(Double actual, String notes) {}
    public record ReopenTaskRequest(Double remains, String notes) {}
    public record ResetTaskRequest(String notes) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public List<TaskDto> listTasks(@PathVariable long projectId, @RequestParam(required = false) Long storyId, @RequestParam(required = false) Boolean unassignedOnly) throws UsecaseException {
        ResultOutput<List<TaskDto>> output = new ResultOutput<>();
        listTasksUseCase.execute(new ListTasksUseCase.Input(projectId, storyId, unassignedOnly), output);
        return output.getResult();
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public TaskDto getTask(@PathVariable long projectId, @PathVariable long taskId) throws UsecaseException {
        ResultOutput<TaskDto> output = new ResultOutput<>();
        getTaskUseCase.execute(new GetTaskUseCase.Input(projectId, taskId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public ResponseEntity<TaskDto> createTask(@PathVariable long projectId, @Valid @RequestBody CreateTaskRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<TaskDto> output = new ResultOutput<>();
        createTaskUseCase.execute(new CreateTaskUseCase.Input(projectId, req.storyId(), req.name(), req.estimate(), req.notes(), req.handlerId(), req.partnerIds(), principal.getAccountId()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public TaskDto updateTask(@PathVariable long projectId, @PathVariable long taskId, @Valid @RequestBody UpdateTaskRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        boolean updateStory = Boolean.TRUE.equals(req.updateStory()) || req.storyId() != null;
        ResultOutput<TaskDto> output = new ResultOutput<>();
        updateTaskUseCase.execute(new UpdateTaskUseCase.Input(projectId, taskId, req.name(), req.handlerId(), req.estimate(), req.remains(), req.actual(), req.status(), req.notes(), req.storyId(), updateStory, req.partnerIds(), principal.getAccountId()), output);
        return output.getResult();
    }

    @PostMapping("/{taskId}/checkout")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public TaskDto checkOutTask(@PathVariable long projectId, @PathVariable long taskId, @Valid @RequestBody CheckOutTaskRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<TaskDto> output = new ResultOutput<>();
        checkOutTaskUseCase.execute(new CheckOutTaskUseCase.Input(projectId, taskId, req.handlerId(), req.partnerIds(), req.notes(), principal.getAccountId()), output);
        return output.getResult();
    }

    @PostMapping("/{taskId}/done")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public TaskDto doneTask(@PathVariable long projectId, @PathVariable long taskId, @RequestBody(required = false) DoneTaskRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<TaskDto> output = new ResultOutput<>();
        doneTaskUseCase.execute(new DoneTaskUseCase.Input(projectId, taskId, req != null ? req.actual() : null, req != null ? req.notes() : null, principal.getAccountId()), output);
        return output.getResult();
    }

    @PostMapping("/{taskId}/reopen")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public TaskDto reopenTask(@PathVariable long projectId, @PathVariable long taskId, @RequestBody(required = false) ReopenTaskRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<TaskDto> output = new ResultOutput<>();
        reopenTaskUseCase.execute(new ReopenTaskUseCase.Input(projectId, taskId, req != null ? req.remains() : null, req != null ? req.notes() : null, principal.getAccountId()), output);
        return output.getResult();
    }

    @PostMapping("/{taskId}/reset")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public TaskDto resetTask(@PathVariable long projectId, @PathVariable long taskId, @RequestBody(required = false) ResetTaskRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<TaskDto> output = new ResultOutput<>();
        resetTaskUseCase.execute(new ResetTaskUseCase.Input(projectId, taskId, req != null ? req.notes() : null, principal.getAccountId()), output);
        return output.getResult();
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public ResponseEntity<Void> deleteTask(@PathVariable long projectId, @PathVariable long taskId) throws UsecaseException {
        deleteTaskUseCase.execute(new DeleteTaskUseCase.Input(projectId, taskId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}