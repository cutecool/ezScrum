package com.ezscrum.story.adapter.in.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.story.adapter.in.web.bean.StoryRestBean;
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

    @Autowired private ListStoriesUseCase listStoriesUseCase;
    @Autowired private GetStoryUseCase getStoryUseCase;
    @Autowired private CreateStoryUseCase createStoryUseCase;
    @Autowired private UpdateStoryUseCase updateStoryUseCase;
    @Autowired private DeleteStoryUseCase deleteStoryUseCase;
    @Autowired private AddStoryTagUseCase addStoryTagUseCase;
    @Autowired private RemoveStoryTagUseCase removeStoryTagUseCase;

    public record CreateStoryRequest(@NotBlank(message = "name is required") String name, Integer estimate, Integer importance, Integer value, String notes, String howToDemo, Long sprintId, List<Long> tagIds) {}
    public record UpdateStoryRequest(String name, Integer status, Integer estimate, Integer importance, Integer value, String notes, String howToDemo, Long sprintId, Boolean updateSprint) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public ApiResponseRestBean<List<StoryRestBean>> listStories(@PathVariable long projectId, @RequestParam(required = false) Long sprintId, @RequestParam(required = false) Boolean unassignedOnly) throws UsecaseException {
        ResultOutput<List<StoryDto>> output = new ResultOutput<>();
        listStoriesUseCase.execute(new ListStoriesUseCase.Input(projectId, sprintId, unassignedOnly), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(StoryRestBean::from).toList());
    }

    @GetMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public ApiResponseRestBean<StoryRestBean> getStory(@PathVariable long projectId, @PathVariable long storyId) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        getStoryUseCase.execute(new GetStoryUseCase.Input(projectId, storyId), output);
        return ApiResponseRestBean.ok(StoryRestBean.from(output.getResult()));
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ResponseEntity<ApiResponseRestBean<StoryRestBean>> createStory(@PathVariable long projectId, @Valid @RequestBody CreateStoryRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        createStoryUseCase.execute(new CreateStoryUseCase.Input(projectId, req.name(), req.estimate(), req.importance(), req.value(), req.notes(), req.howToDemo(), req.sprintId(), req.tagIds(), principal.getAccountId()), output);
        StoryRestBean bean = StoryRestBean.from(output.getResult());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseRestBean.created(bean, bean.id()));
    }

    @PutMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'sprintBacklog')")
    public ApiResponseRestBean<StoryRestBean> updateStory(@PathVariable long projectId, @PathVariable long storyId, @Valid @RequestBody UpdateStoryRequest req, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        boolean updateSprint = Boolean.TRUE.equals(req.updateSprint()) || req.sprintId() != null;
        ResultOutput<StoryDto> output = new ResultOutput<>();
        updateStoryUseCase.execute(new UpdateStoryUseCase.Input(projectId, storyId, req.name(), req.status(), req.estimate(), req.importance(), req.value(), req.notes(), req.howToDemo(), req.sprintId(), updateSprint, principal.getAccountId()), output);
        return ApiResponseRestBean.ok(StoryRestBean.from(output.getResult()));
    }

    @DeleteMapping("/{storyId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ResponseEntity<Void> deleteStory(@PathVariable long projectId, @PathVariable long storyId) throws UsecaseException {
        deleteStoryUseCase.execute(new DeleteStoryUseCase.Input(projectId, storyId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{storyId}/tags/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ApiResponseRestBean<StoryRestBean> addTag(@PathVariable long projectId, @PathVariable long storyId, @PathVariable long tagId) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        addStoryTagUseCase.execute(new AddStoryTagUseCase.Input(projectId, storyId, tagId), output);
        return ApiResponseRestBean.ok(StoryRestBean.from(output.getResult()));
    }

    @DeleteMapping("/{storyId}/tags/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ApiResponseRestBean<StoryRestBean> removeTag(@PathVariable long projectId, @PathVariable long storyId, @PathVariable long tagId) throws UsecaseException {
        ResultOutput<StoryDto> output = new ResultOutput<>();
        removeStoryTagUseCase.execute(new RemoveStoryTagUseCase.Input(projectId, storyId, tagId), output);
        return ApiResponseRestBean.ok(StoryRestBean.from(output.getResult()));
    }
}