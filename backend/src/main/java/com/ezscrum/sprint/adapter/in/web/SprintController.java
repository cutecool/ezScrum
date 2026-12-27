package com.ezscrum.sprint.adapter.in.web;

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
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.sprint.application.usecase.AssignStoryToSprintUseCase;
import com.ezscrum.sprint.application.usecase.CreateSprintUseCase;
import com.ezscrum.sprint.application.usecase.DeleteSprintUseCase;
import com.ezscrum.sprint.application.usecase.DropStoryFromSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetSprintUseCase;
import com.ezscrum.sprint.application.usecase.ListSprintsUseCase;
import com.ezscrum.sprint.application.usecase.MoveSprintUseCase;
import com.ezscrum.sprint.application.usecase.UpdateSprintUseCase;
import com.ezscrum.story.application.service.StoryService.StoryDto;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/sprints")
@Tag(name = "Sprints", description = "Sprint plan, sprint backlog story assignment, and current sprint lookup")
public class SprintController {

    private final ListSprintsUseCase listSprintsUseCase;
    private final GetCurrentSprintUseCase getCurrentSprintUseCase;
    private final GetSprintUseCase getSprintUseCase;
    private final CreateSprintUseCase createSprintUseCase;
    private final UpdateSprintUseCase updateSprintUseCase;
    private final DeleteSprintUseCase deleteSprintUseCase;
    private final MoveSprintUseCase moveSprintUseCase;
    private final AssignStoryToSprintUseCase assignStoryToSprintUseCase;
    private final DropStoryFromSprintUseCase dropStoryFromSprintUseCase;

    public SprintController(ListSprintsUseCase listSprintsUseCase,
                            GetCurrentSprintUseCase getCurrentSprintUseCase,
                            GetSprintUseCase getSprintUseCase,
                            CreateSprintUseCase createSprintUseCase,
                            UpdateSprintUseCase updateSprintUseCase,
                            DeleteSprintUseCase deleteSprintUseCase,
                            MoveSprintUseCase moveSprintUseCase,
                            AssignStoryToSprintUseCase assignStoryToSprintUseCase,
                            DropStoryFromSprintUseCase dropStoryFromSprintUseCase) {
        this.listSprintsUseCase = listSprintsUseCase;
        this.getCurrentSprintUseCase = getCurrentSprintUseCase;
        this.getSprintUseCase = getSprintUseCase;
        this.createSprintUseCase = createSprintUseCase;
        this.updateSprintUseCase = updateSprintUseCase;
        this.deleteSprintUseCase = deleteSprintUseCase;
        this.moveSprintUseCase = moveSprintUseCase;
        this.assignStoryToSprintUseCase = assignStoryToSprintUseCase;
        this.dropStoryFromSprintUseCase = dropStoryFromSprintUseCase;
    }

    public record SprintRequest(String goal, Integer interval, Integer members, Integer availableHours, Integer focusFactor, String startDate, String endDate, String demoDate, String demoPlace, String dailyInfo) {}
    public record MoveSprintRequest(long oldSprintId, long newSprintId) {}

    @GetMapping
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public List<SprintDto> listSprints(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<SprintDto>> output = new ResultOutput<>();
        listSprintsUseCase.execute(new ListSprintsUseCase.Input(projectId), output);
        return output.getResult();
    }

    @GetMapping("/current")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public SprintDto getCurrentSprint(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<SprintDto> output = new ResultOutput<>();
        getCurrentSprintUseCase.execute(new GetCurrentSprintUseCase.Input(projectId), output);
        return output.getResult();
    }

    @GetMapping("/{sprintId}")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public SprintDto getSprint(@PathVariable long projectId, @PathVariable long sprintId) throws UsecaseException {
        ResultOutput<SprintDto> output = new ResultOutput<>();
        getSprintUseCase.execute(new GetSprintUseCase.Input(projectId, sprintId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public ResponseEntity<SprintDto> createSprint(@PathVariable long projectId, @Valid @RequestBody SprintRequest req) throws UsecaseException {
        ResultOutput<SprintDto> output = new ResultOutput<>();
        createSprintUseCase.execute(new CreateSprintUseCase.Input(projectId, req.goal(), req.interval(), req.members(), req.availableHours(), req.focusFactor(), req.startDate(), req.endDate(), req.demoDate(), req.demoPlace(), req.dailyInfo()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{sprintId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public SprintDto updateSprint(@PathVariable long projectId, @PathVariable long sprintId, @Valid @RequestBody SprintRequest req) throws UsecaseException {
        ResultOutput<SprintDto> output = new ResultOutput<>();
        updateSprintUseCase.execute(new UpdateSprintUseCase.Input(projectId, sprintId, req.goal(), req.interval(), req.members(), req.availableHours(), req.focusFactor(), req.startDate(), req.endDate(), req.demoDate(), req.demoPlace(), req.dailyInfo()), output);
        return output.getResult();
    }

    @DeleteMapping("/{sprintId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public ResponseEntity<Void> deleteSprint(@PathVariable long projectId, @PathVariable long sprintId) throws UsecaseException {
        deleteSprintUseCase.execute(new DeleteSprintUseCase.Input(projectId, sprintId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/move")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public List<SprintDto> moveSprint(@PathVariable long projectId, @Valid @RequestBody MoveSprintRequest req) throws UsecaseException {
        ResultOutput<List<SprintDto>> output = new ResultOutput<>();
        moveSprintUseCase.execute(new MoveSprintUseCase.Input(projectId, req.oldSprintId(), req.newSprintId()), output);
        return output.getResult();
    }

    @PostMapping("/{sprintId}/stories/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public StoryDto assignStory(@PathVariable long projectId, @PathVariable long sprintId, @PathVariable long storyId, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        assignStoryToSprintUseCase.execute(new AssignStoryToSprintUseCase.Input(projectId, sprintId, storyId, principal.getAccountId()), output);
        return output.getResult();
    }

    @DeleteMapping("/{sprintId}/stories/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public StoryDto dropStory(@PathVariable long projectId, @PathVariable long sprintId, @PathVariable long storyId, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        dropStoryFromSprintUseCase.execute(new DropStoryFromSprintUseCase.Input(projectId, sprintId, storyId, principal.getAccountId()), output);
        return output.getResult();
    }
}