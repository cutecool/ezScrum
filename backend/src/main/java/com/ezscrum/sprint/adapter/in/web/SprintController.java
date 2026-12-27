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
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.story.application.service.StoryService.StoryDto;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/sprints")
@Tag(name = "Sprints", description = "Sprint plan, sprint backlog story assignment, and current sprint lookup")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    public record SprintRequest(
            String goal,
            Integer interval,
            Integer members,
            Integer availableHours,
            Integer focusFactor,
            String startDate,
            String endDate,
            String demoDate,
            String demoPlace,
            String dailyInfo
    ) {
    }

    public record MoveSprintRequest(long oldSprintId, long newSprintId) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public List<SprintDto> listSprints(@PathVariable long projectId) {
        return sprintService.listSprints(projectId);
    }

    @GetMapping("/current")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public SprintDto getCurrentSprint(@PathVariable long projectId) {
        return sprintService.getCurrentOrLatestSprint(projectId);
    }

    @GetMapping("/{sprintId}")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public SprintDto getSprint(@PathVariable long projectId, @PathVariable long sprintId) {
        return sprintService.getSprint(projectId, sprintId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public ResponseEntity<SprintDto> createSprint(@PathVariable long projectId,
                                                  @Valid @RequestBody SprintRequest req) {
        SprintDto created = sprintService.createSprint(
                projectId, req.goal(), req.interval(), req.members(),
                req.availableHours(), req.focusFactor(),
                req.startDate(), req.endDate(), req.demoDate(),
                req.demoPlace(), req.dailyInfo());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{sprintId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public SprintDto updateSprint(@PathVariable long projectId,
                                  @PathVariable long sprintId,
                                  @Valid @RequestBody SprintRequest req) {
        return sprintService.updateSprint(
                projectId, sprintId, req.goal(), req.interval(), req.members(),
                req.availableHours(), req.focusFactor(),
                req.startDate(), req.endDate(), req.demoDate(),
                req.demoPlace(), req.dailyInfo());
    }

    @DeleteMapping("/{sprintId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public ResponseEntity<Void> deleteSprint(@PathVariable long projectId, @PathVariable long sprintId) {
        sprintService.deleteSprint(projectId, sprintId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/move")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public List<SprintDto> moveSprint(@PathVariable long projectId,
                                      @Valid @RequestBody MoveSprintRequest req) {
        return sprintService.moveSprint(projectId, req.oldSprintId(), req.newSprintId());
    }

    @PostMapping("/{sprintId}/stories/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public StoryDto assignStory(@PathVariable long projectId,
                                @PathVariable long sprintId,
                                @PathVariable long storyId,
                                @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return sprintService.assignStory(projectId, sprintId, storyId, principal.getAccountId());
    }

    @DeleteMapping("/{sprintId}/stories/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'sprintBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintPlan')")
    public StoryDto dropStory(@PathVariable long projectId,
                              @PathVariable long sprintId,
                              @PathVariable long storyId,
                              @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return sprintService.dropStory(projectId, sprintId, storyId, principal.getAccountId());
    }
}
