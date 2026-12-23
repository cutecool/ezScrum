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

import com.ezscrum.application.service.TagService;
import com.ezscrum.application.service.TagService.TagDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tags")
@Tag(name = "Tags", description = "Project tag management")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    public record TagRequest(@NotBlank(message = "name is required") String name) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "List all tags in a project")
    public List<TagDto> listTags(@PathVariable long projectId) {
        return tagService.listTags(projectId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Create a new tag in a project")
    public ResponseEntity<TagDto> createTag(@PathVariable long projectId, @Valid @RequestBody TagRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.createTag(projectId, req.name()));
    }

    @PutMapping("/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Rename a tag")
    public TagDto updateTag(@PathVariable long projectId,
                            @PathVariable long tagId,
                            @Valid @RequestBody TagRequest req) {
        return tagService.updateTag(projectId, tagId, req.name());
    }

    @DeleteMapping("/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    @Operation(summary = "Delete a tag")
    public ResponseEntity<Void> deleteTag(@PathVariable long projectId, @PathVariable long tagId) {
        tagService.deleteTag(projectId, tagId);
        return ResponseEntity.noContent().build();
    }
}
