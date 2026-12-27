package com.ezscrum.release.adapter.in.web;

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

import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;
import com.ezscrum.release.application.usecase.CreateReleaseUseCase;
import com.ezscrum.release.application.usecase.DeleteReleaseUseCase;
import com.ezscrum.release.application.usecase.GetReleaseUseCase;
import com.ezscrum.release.application.usecase.ListReleaseStoriesUseCase;
import com.ezscrum.release.application.usecase.ListReleasesUseCase;
import com.ezscrum.release.application.usecase.UpdateReleaseUseCase;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.story.application.service.StoryService.StoryDto;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/releases")
@Tag(name = "Releases", description = "Release plan management")
public class ReleaseController {

    private final ListReleasesUseCase listReleasesUseCase;
    private final GetReleaseUseCase getReleaseUseCase;
    private final ListReleaseStoriesUseCase listReleaseStoriesUseCase;
    private final CreateReleaseUseCase createReleaseUseCase;
    private final UpdateReleaseUseCase updateReleaseUseCase;
    private final DeleteReleaseUseCase deleteReleaseUseCase;

    public ReleaseController(ListReleasesUseCase listReleasesUseCase, GetReleaseUseCase getReleaseUseCase,
                             ListReleaseStoriesUseCase listReleaseStoriesUseCase, CreateReleaseUseCase createReleaseUseCase,
                             UpdateReleaseUseCase updateReleaseUseCase, DeleteReleaseUseCase deleteReleaseUseCase) {
        this.listReleasesUseCase = listReleasesUseCase;
        this.getReleaseUseCase = getReleaseUseCase;
        this.listReleaseStoriesUseCase = listReleaseStoriesUseCase;
        this.createReleaseUseCase = createReleaseUseCase;
        this.updateReleaseUseCase = updateReleaseUseCase;
        this.deleteReleaseUseCase = deleteReleaseUseCase;
    }

    public record CreateReleaseRequest(@NotBlank(message = "name is required") String name, String description, @NotBlank(message = "startDate is required") String startDate, @NotBlank(message = "dueDate is required") String dueDate) {}
    public record UpdateReleaseRequest(String name, String description, String startDate, String dueDate) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan') or @ezAuth.canAccessProject(#projectId)")
    public List<ReleaseDto> listReleases(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<ReleaseDto>> output = new ResultOutput<>();
        listReleasesUseCase.execute(new ListReleasesUseCase.Input(projectId), output);
        return output.getResult();
    }

    @GetMapping("/{releaseId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan') or @ezAuth.canAccessProject(#projectId)")
    public ReleaseDto getRelease(@PathVariable long projectId, @PathVariable long releaseId) throws UsecaseException {
        ResultOutput<ReleaseDto> output = new ResultOutput<>();
        getReleaseUseCase.execute(new GetReleaseUseCase.Input(projectId, releaseId), output);
        return output.getResult();
    }

    @GetMapping("/{releaseId}/stories")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan') or @ezAuth.canAccessProject(#projectId)")
    public List<StoryDto> listReleaseStories(@PathVariable long projectId, @PathVariable long releaseId) throws UsecaseException {
        ResultOutput<List<StoryDto>> output = new ResultOutput<>();
        listReleaseStoriesUseCase.execute(new ListReleaseStoriesUseCase.Input(projectId, releaseId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    public ResponseEntity<ReleaseDto> createRelease(@PathVariable long projectId, @Valid @RequestBody CreateReleaseRequest req) throws UsecaseException {
        ResultOutput<ReleaseDto> output = new ResultOutput<>();
        createReleaseUseCase.execute(new CreateReleaseUseCase.Input(projectId, req.name(), req.description(), req.startDate(), req.dueDate()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{releaseId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    public ReleaseDto updateRelease(@PathVariable long projectId, @PathVariable long releaseId, @Valid @RequestBody UpdateReleaseRequest req) throws UsecaseException {
        ResultOutput<ReleaseDto> output = new ResultOutput<>();
        updateReleaseUseCase.execute(new UpdateReleaseUseCase.Input(projectId, releaseId, req.name(), req.description(), req.startDate(), req.dueDate()), output);
        return output.getResult();
    }

    @DeleteMapping("/{releaseId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    public ResponseEntity<Void> deleteRelease(@PathVariable long projectId, @PathVariable long releaseId) throws UsecaseException {
        deleteReleaseUseCase.execute(new DeleteReleaseUseCase.Input(projectId, releaseId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}