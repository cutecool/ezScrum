package com.ezscrum.tag.adapter.in.web;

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

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.tag.application.usecase.CreateTagUseCase;
import com.ezscrum.tag.application.usecase.DeleteTagUseCase;
import com.ezscrum.tag.application.usecase.ListTagsUseCase;
import com.ezscrum.tag.application.usecase.UpdateTagUseCase;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/tags")
@Tag(name = "Tags", description = "Project tag management")
public class TagController {

    private final ListTagsUseCase listTagsUseCase;
    private final CreateTagUseCase createTagUseCase;
    private final UpdateTagUseCase updateTagUseCase;
    private final DeleteTagUseCase deleteTagUseCase;

    public TagController(ListTagsUseCase listTagsUseCase, CreateTagUseCase createTagUseCase,
                         UpdateTagUseCase updateTagUseCase, DeleteTagUseCase deleteTagUseCase) {
        this.listTagsUseCase = listTagsUseCase;
        this.createTagUseCase = createTagUseCase;
        this.updateTagUseCase = updateTagUseCase;
        this.deleteTagUseCase = deleteTagUseCase;
    }

    public record TagRequest(@NotBlank(message = "name is required") String name) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public List<TagDto> listTags(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<TagDto>> output = new ResultOutput<>();
        listTagsUseCase.execute(new ListTagsUseCase.Input(projectId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ResponseEntity<TagDto> createTag(@PathVariable long projectId, @Valid @RequestBody TagRequest req) throws UsecaseException {
        ResultOutput<TagDto> output = new ResultOutput<>();
        createTagUseCase.execute(new CreateTagUseCase.Input(projectId, req.name()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public TagDto updateTag(@PathVariable long projectId, @PathVariable long tagId, @Valid @RequestBody TagRequest req) throws UsecaseException {
        ResultOutput<TagDto> output = new ResultOutput<>();
        updateTagUseCase.execute(new UpdateTagUseCase.Input(projectId, tagId, req.name()), output);
        return output.getResult();
    }

    @DeleteMapping("/{tagId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ResponseEntity<Void> deleteTag(@PathVariable long projectId, @PathVariable long tagId) throws UsecaseException {
        deleteTagUseCase.execute(new DeleteTagUseCase.Input(projectId, tagId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}