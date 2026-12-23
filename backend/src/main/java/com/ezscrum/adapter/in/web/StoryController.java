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

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.application.service.StoryService;
import com.ezscrum.application.service.StoryService.StoryDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/stories")
@Tag(name = "Product Backlog (Stories)", description = "Story CRUD, sprint assignment, and tag attachment with batch N+1-free queries")
public class StoryController {

    private final StoryService storyService;

    public StoryController(StoryService storyService) {
        this.storyService = storyService;
    }

    public record CreateStoryRequest(
            @NotBlank(message = "name is required") String name,
            Integer estimate,
            Integer importance,
            Integer value,
            String notes,
            String howToDemo,
            Long sprintId,
            List<Long> tagIds
    ) {
    }

    public record UpdateStoryRequest(
            String name,
            Integer status,
            Integer estimate,
            Integer importance,
            Integer value,
            String notes,
            String howToDemo,
            Long sprintId,
            Boolean updateSprint
    ) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    @Operation(summary = "List stories in a project (optionally filtered by sprintId or unassignedOnly)")
    public List<StoryDto> listStories(@PathVariable long projectId,
                                      @RequestParam(required = false) Long sprintId,
                                      @RequestParam(required = false) Boolean unassignedOnly) {
        return storyService.listStories(projectId, sprintId, unassignedOnly);
    }

    @GetMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    @Operation(summary = "Get a single story with its tags and attachment metadata")
    public StoryDto getStory(@PathVariable long projectId, @PathVariable long storyId) {
        return storyService.getStory(projectId, storyId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Create a new story in the product backlog")
    public ResponseEntity<StoryDto> createStory(@PathVariable long projectId,
                                                @Valid @RequestBody CreateStoryRequest req,
                                                @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        StoryDto created = storyService.createStory(
                projectId,
                req.name(),
                req.estimate(),
                req.importance(),
                req.value(),
                req.notes(),
                req.howToDemo(),
                req.sprintId(),
                req.tagIds(),
                principal.getAccountId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    @Operation(summary = "Update an existing story and record change history")
    public StoryDto updateStory(@PathVariable long projectId,
                                @PathVariable long storyId,
                                @Valid @RequestBody UpdateStoryRequest req,
                                @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        boolean updateSprint = Boolean.TRUE.equals(req.updateSprint()) || req.sprintId() != null;
        return storyService.updateStory(
                projectId,
                storyId,
                req.name(),
                req.status(),
                req.estimate(),
                req.importance(),
                req.value(),
                req.notes(),
                req.howToDemo(),
                req.sprintId(),
                updateSprint,
                principal.getAccountId()
        );
    }

    @DeleteMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Delete a story")
    public ResponseEntity<Void> deleteStory(@PathVariable long projectId, @PathVariable long storyId) {
        storyService.deleteStory(projectId, storyId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{storyId}/tags/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Attach a tag to a story")
    public StoryDto addTag(@PathVariable long projectId, @PathVariable long storyId, @PathVariable long tagId) {
        return storyService.addTag(projectId, storyId, tagId);
    }

    @DeleteMapping("/{storyId}/tags/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Detach a tag from a story")
    public StoryDto removeTag(@PathVariable long projectId, @PathVariable long storyId, @PathVariable long tagId) {
        return storyService.removeTag(projectId, storyId, tagId);
    }
}
