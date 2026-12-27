package com.ezscrum.story.adapter.in.web;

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
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.story.application.usecase.AddStoryTagUseCase;
import com.ezscrum.story.application.usecase.CreateStoryUseCase;
import com.ezscrum.story.application.usecase.DeleteStoryUseCase;
import com.ezscrum.story.application.usecase.GetStoryUseCase;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.story.application.usecase.RemoveStoryTagUseCase;
import com.ezscrum.story.application.usecase.UpdateStoryUseCase;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/stories")
@Tag(name = "Product Backlog (Stories)", description = "Story CRUD, sprint assignment, and tag attachment with batch N+1-free queries")
public class StoryController {

    private final ListStoriesUseCase listStoriesUseCase;
    private final GetStoryUseCase getStoryUseCase;
    private final CreateStoryUseCase createStoryUseCase;
    private final UpdateStoryUseCase updateStoryUseCase;
    private final DeleteStoryUseCase deleteStoryUseCase;
    private final AddStoryTagUseCase addStoryTagUseCase;
    private final RemoveStoryTagUseCase removeStoryTagUseCase;

    public StoryController(ListStoriesUseCase listStoriesUseCase,
                           GetStoryUseCase getStoryUseCase,
                           CreateStoryUseCase createStoryUseCase,
                           UpdateStoryUseCase updateStoryUseCase,
                           DeleteStoryUseCase deleteStoryUseCase,
                           AddStoryTagUseCase addStoryTagUseCase,
                           RemoveStoryTagUseCase removeStoryTagUseCase) {
        this.listStoriesUseCase = listStoriesUseCase;
        this.getStoryUseCase = getStoryUseCase;
        this.createStoryUseCase = createStoryUseCase;
        this.updateStoryUseCase = updateStoryUseCase;
        this.deleteStoryUseCase = deleteStoryUseCase;
        this.addStoryTagUseCase = addStoryTagUseCase;
        this.removeStoryTagUseCase = removeStoryTagUseCase;
    }

    public record CreateStoryRequest(@NotBlank(message = "name is required") String name, Integer estimate, Integer importance, Integer value, String notes, String howToDemo, Long sprintId, List<Long> tagIds) {}
    public record UpdateStoryRequest(String name, Integer status, Integer estimate, Integer importance, Integer value, String notes, String howToDemo, Long sprintId, Boolean updateSprint) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public List<StoryDto> listStories(@PathVariable long projectId, @RequestParam(required = false) Long sprintId, @RequestParam(required = false) Boolean unassignedOnly) throws UsecaseException {
        ResultOutput<List<StoryDto>> output = new ResultOutput<>();
        listStoriesUseCase.execute(new ListStoriesUseCase.Input(projectId, sprintId, unassignedOnly), output);
        return output.getResult();
    }

    @GetMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public StoryDto getStory(@PathVariable long projectId, @PathVariable long storyId) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        getStoryUseCase.execute(new GetStoryUseCase.Input(projectId, storyId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ResponseEntity<StoryDto> createStory(@PathVariable long projectId, @Valid @RequestBody CreateStoryRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        createStoryUseCase.execute(new CreateStoryUseCase.Input(projectId, req.name(), req.estimate(), req.importance(), req.value(), req.notes(), req.howToDemo(), req.sprintId(), req.tagIds(), principal.getAccountId()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public StoryDto updateStory(@PathVariable long projectId, @PathVariable long storyId, @Valid @RequestBody UpdateStoryRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        boolean updateSprint = Boolean.TRUE.equals(req.updateSprint()) || req.sprintId() != null;
        ResultOutput<StoryDto> output = new ResultOutput<>();
        updateStoryUseCase.execute(new UpdateStoryUseCase.Input(projectId, storyId, req.name(), req.status(), req.estimate(), req.importance(), req.value(), req.notes(), req.howToDemo(), req.sprintId(), updateSprint, principal.getAccountId()), output);
        return output.getResult();
    }

    @DeleteMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ResponseEntity<Void> deleteStory(@PathVariable long projectId, @PathVariable long storyId) throws UsecaseException {
        deleteStoryUseCase.execute(new DeleteStoryUseCase.Input(projectId, storyId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{storyId}/tags/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public StoryDto addTag(@PathVariable long projectId, @PathVariable long storyId, @PathVariable long tagId) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        addStoryTagUseCase.execute(new AddStoryTagUseCase.Input(projectId, storyId, tagId), output);
        return output.getResult();
    }

    @DeleteMapping("/{storyId}/tags/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public StoryDto removeTag(@PathVariable long projectId, @PathVariable long storyId, @PathVariable long tagId) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        removeStoryTagUseCase.execute(new RemoveStoryTagUseCase.Input(projectId, storyId, tagId), output);
        return output.getResult();
    }
}