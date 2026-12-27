package com.ezscrum.retrospective.adapter.in.web;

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

import com.ezscrum.retrospective.application.service.RetrospectiveService;
import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/retrospectives")
@Tag(name = "Retrospectives", description = "Sprint retrospective management (Good / Improvement items)")
public class RetrospectiveController {

    private final RetrospectiveService retrospectiveService;

    public RetrospectiveController(RetrospectiveService retrospectiveService) {
        this.retrospectiveService = retrospectiveService;
    }

    public record CreateRetrospectiveRequest(
            long sprintId,
            @NotBlank(message = "name is required") String name,
            String description,
            String type,
            String status
    ) {
    }

    public record UpdateRetrospectiveRequest(
            Long sprintId,
            String name,
            String description,
            String type,
            String status
    ) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public List<RetrospectiveDto> listRetrospectives(@PathVariable long projectId,
                                                     @RequestParam(required = false) Long sprintId) {
        return retrospectiveService.listRetrospectives(projectId, sprintId);
    }

    @GetMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public RetrospectiveDto getRetrospective(@PathVariable long projectId, @PathVariable long retroId) {
        return retrospectiveService.getRetrospective(projectId, retroId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ResponseEntity<RetrospectiveDto> createRetrospective(@PathVariable long projectId,
                                                                @Valid @RequestBody CreateRetrospectiveRequest req) {
        RetrospectiveDto created = retrospectiveService.createRetrospective(
                projectId, req.sprintId(), req.name(), req.description(), req.type(), req.status());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public RetrospectiveDto updateRetrospective(@PathVariable long projectId,
                                                @PathVariable long retroId,
                                                @Valid @RequestBody UpdateRetrospectiveRequest req) {
        return retrospectiveService.updateRetrospective(
                projectId, retroId, req.sprintId(), req.name(), req.description(), req.type(), req.status());
    }

    @DeleteMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ResponseEntity<Void> deleteRetrospective(@PathVariable long projectId, @PathVariable long retroId) {
        retrospectiveService.deleteRetrospective(projectId, retroId);
        return ResponseEntity.noContent().build();
    }
}
