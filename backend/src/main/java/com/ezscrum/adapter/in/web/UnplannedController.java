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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.domain.enums.UnplannedStatus;
import com.ezscrum.application.service.UnplannedService;
import com.ezscrum.application.service.UnplannedService.UnplannedDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/unplanned")
@Tag(name = "Unplanned Items", description = "Sprint unplanned item management")
public class UnplannedController {

    private final UnplannedService unplannedService;

    public UnplannedController(UnplannedService unplannedService) {
        this.unplannedService = unplannedService;
    }

    public record CreateUnplannedRequest(
            long sprintId,
            @NotBlank(message = "name is required") String name,
            Long handlerId,
            Integer estimation,
            Integer actual,
            UnplannedStatus status,
            String notes,
            List<Long> partnerIds
    ) {
    }

    public record UpdateUnplannedRequest(
            Long sprintId,
            String name,
            Long handlerId,
            Integer estimation,
            Integer actual,
            UnplannedStatus status,
            String notes,
            List<Long> partnerIds
    ) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    @Operation(summary = "List unplanned items (all sprints or filtered by sprintId)")
    public List<UnplannedDto> listUnplanned(@PathVariable long projectId,
                                            @RequestParam(required = false) Long sprintId) {
        return unplannedService.listUnplanned(projectId, sprintId);
    }

    @GetMapping("/{unplannedId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    @Operation(summary = "Get unplanned item details")
    public UnplannedDto getUnplanned(@PathVariable long projectId, @PathVariable long unplannedId) {
        return unplannedService.getUnplanned(projectId, unplannedId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    @Operation(summary = "Create an unplanned item")
    public ResponseEntity<UnplannedDto> createUnplanned(@PathVariable long projectId,
                                                        @Valid @RequestBody CreateUnplannedRequest req) {
        UnplannedDto created = unplannedService.createUnplanned(
                projectId, req.sprintId(), req.name(), req.handlerId(),
                req.estimation(), req.actual(), req.status(), req.notes(), req.partnerIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{unplannedId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    @Operation(summary = "Update an unplanned item")
    public UnplannedDto updateUnplanned(@PathVariable long projectId,
                                        @PathVariable long unplannedId,
                                        @Valid @RequestBody UpdateUnplannedRequest req) {
        return unplannedService.updateUnplanned(
                projectId, unplannedId, req.sprintId(), req.name(), req.handlerId(),
                req.estimation(), req.actual(), req.status(), req.notes(), req.partnerIds());
    }

    @DeleteMapping("/{unplannedId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    @Operation(summary = "Delete an unplanned item")
    public ResponseEntity<Void> deleteUnplanned(@PathVariable long projectId, @PathVariable long unplannedId) {
        unplannedService.deleteUnplanned(projectId, unplannedId);
        return ResponseEntity.noContent().build();
    }
}
