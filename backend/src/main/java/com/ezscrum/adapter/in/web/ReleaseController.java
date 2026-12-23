package com.ezscrum.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.application.service.ReleaseService;
import com.ezscrum.application.service.ReleaseService.ReleaseDto;
import com.ezscrum.application.service.StoryService.StoryDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/releases")
@Tag(name = "Releases", description = "Release plan management")
public class ReleaseController {

    private final ReleaseService releaseService;

    public ReleaseController(ReleaseService releaseService) {
        this.releaseService = releaseService;
    }

    public record CreateReleaseRequest(
            @NotBlank(message = "name is required") String name,
            String description,
            @NotBlank(message = "startDate is required") String startDate,
            @NotBlank(message = "dueDate is required") String dueDate
    ) {
    }

    public record UpdateReleaseRequest(
            String name,
            String description,
            String startDate,
            String dueDate
    ) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan') or @ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "List all releases in a project ordered newest first")
    public List<ReleaseDto> listReleases(@PathVariable long projectId) {
        return releaseService.listReleases(projectId);
    }

    @GetMapping("/{releaseId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan') or @ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "Get release details including matching sprint IDs")
    public ReleaseDto getRelease(@PathVariable long projectId, @PathVariable long releaseId) {
        return releaseService.getRelease(projectId, releaseId);
    }

    @GetMapping("/{releaseId}/stories")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan') or @ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "List all stories belonging to sprints within this release")
    public List<StoryDto> listReleaseStories(@PathVariable long projectId, @PathVariable long releaseId) {
        return releaseService.listReleaseStories(projectId, releaseId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    @Operation(summary = "Create a new release")
    public ResponseEntity<ReleaseDto> createRelease(@PathVariable long projectId,
                                                    @Valid @RequestBody CreateReleaseRequest req) {
        ReleaseDto created = releaseService.createRelease(
                projectId, req.name(), req.description(), req.startDate(), req.dueDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{releaseId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    @Operation(summary = "Update a release")
    public ReleaseDto updateRelease(@PathVariable long projectId,
                                    @PathVariable long releaseId,
                                    @Valid @RequestBody UpdateReleaseRequest req) {
        return releaseService.updateRelease(
                projectId, releaseId, req.name(), req.description(), req.startDate(), req.dueDate());
    }

    @DeleteMapping("/{releaseId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    @Operation(summary = "Delete a release")
    public ResponseEntity<Void> deleteRelease(@PathVariable long projectId, @PathVariable long releaseId) {
        releaseService.deleteRelease(projectId, releaseId);
        return ResponseEntity.noContent().build();
    }
}
