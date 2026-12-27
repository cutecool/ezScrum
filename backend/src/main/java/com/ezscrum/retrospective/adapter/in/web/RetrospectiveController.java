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

import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.retrospective.application.usecase.CreateRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.DeleteRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.GetRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.ListRetrospectivesUseCase;
import com.ezscrum.retrospective.application.usecase.UpdateRetrospectiveUseCase;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/retrospectives")
@Tag(name = "Retrospectives", description = "Sprint retrospective management (Good / Improvement items)")
public class RetrospectiveController {

    private final ListRetrospectivesUseCase listRetrospectivesUseCase;
    private final GetRetrospectiveUseCase getRetrospectiveUseCase;
    private final CreateRetrospectiveUseCase createRetrospectiveUseCase;
    private final UpdateRetrospectiveUseCase updateRetrospectiveUseCase;
    private final DeleteRetrospectiveUseCase deleteRetrospectiveUseCase;

    public RetrospectiveController(ListRetrospectivesUseCase listRetrospectivesUseCase,
                                   GetRetrospectiveUseCase getRetrospectiveUseCase,
                                   CreateRetrospectiveUseCase createRetrospectiveUseCase,
                                   UpdateRetrospectiveUseCase updateRetrospectiveUseCase,
                                   DeleteRetrospectiveUseCase deleteRetrospectiveUseCase) {
        this.listRetrospectivesUseCase = listRetrospectivesUseCase;
        this.getRetrospectiveUseCase = getRetrospectiveUseCase;
        this.createRetrospectiveUseCase = createRetrospectiveUseCase;
        this.updateRetrospectiveUseCase = updateRetrospectiveUseCase;
        this.deleteRetrospectiveUseCase = deleteRetrospectiveUseCase;
    }

    public record CreateRetrospectiveRequest(long sprintId, @NotBlank(message = "name is required") String name, String description, String type, String status) {}
    public record UpdateRetrospectiveRequest(Long sprintId, String name, String description, String type, String status) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public List<RetrospectiveDto> listRetrospectives(@PathVariable long projectId, @RequestParam(required = false) Long sprintId) throws UsecaseException {
        ResultOutput<List<RetrospectiveDto>> output = new ResultOutput<>();
        listRetrospectivesUseCase.execute(new ListRetrospectivesUseCase.Input(projectId, sprintId), output);
        return output.getResult();
    }

    @GetMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public RetrospectiveDto getRetrospective(@PathVariable long projectId, @PathVariable long retroId) throws UsecaseException {
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        getRetrospectiveUseCase.execute(new GetRetrospectiveUseCase.Input(projectId, retroId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ResponseEntity<RetrospectiveDto> createRetrospective(@PathVariable long projectId, @Valid @RequestBody CreateRetrospectiveRequest req) throws UsecaseException {
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        createRetrospectiveUseCase.execute(new CreateRetrospectiveUseCase.Input(projectId, req.sprintId(), req.name(), req.description(), req.type(), req.status()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public RetrospectiveDto updateRetrospective(@PathVariable long projectId, @PathVariable long retroId, @Valid @RequestBody UpdateRetrospectiveRequest req) throws UsecaseException {
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        updateRetrospectiveUseCase.execute(new UpdateRetrospectiveUseCase.Input(projectId, retroId, req.sprintId(), req.name(), req.description(), req.type(), req.status()), output);
        return output.getResult();
    }

    @DeleteMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ResponseEntity<Void> deleteRetrospective(@PathVariable long projectId, @PathVariable long retroId) throws UsecaseException {
        deleteRetrospectiveUseCase.execute(new DeleteRetrospectiveUseCase.Input(projectId, retroId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}