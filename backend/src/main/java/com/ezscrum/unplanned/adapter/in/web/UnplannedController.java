package com.ezscrum.unplanned.adapter.in.web;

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

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.application.usecase.CreateUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.DeleteUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.GetUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.ListUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.UpdateUnplannedUseCase;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/unplanned")
@Tag(name = "Unplanned Items", description = "Sprint unplanned item management")
public class UnplannedController {

    private final ListUnplannedUseCase listUnplannedUseCase;
    private final GetUnplannedUseCase getUnplannedUseCase;
    private final CreateUnplannedUseCase createUnplannedUseCase;
    private final UpdateUnplannedUseCase updateUnplannedUseCase;
    private final DeleteUnplannedUseCase deleteUnplannedUseCase;

    public UnplannedController(ListUnplannedUseCase listUnplannedUseCase, GetUnplannedUseCase getUnplannedUseCase,
                               CreateUnplannedUseCase createUnplannedUseCase, UpdateUnplannedUseCase updateUnplannedUseCase,
                               DeleteUnplannedUseCase deleteUnplannedUseCase) {
        this.listUnplannedUseCase = listUnplannedUseCase;
        this.getUnplannedUseCase = getUnplannedUseCase;
        this.createUnplannedUseCase = createUnplannedUseCase;
        this.updateUnplannedUseCase = updateUnplannedUseCase;
        this.deleteUnplannedUseCase = deleteUnplannedUseCase;
    }

    public record CreateUnplannedRequest(long sprintId, @NotBlank(message = "name is required") String name, Long handlerId, Integer estimation, Integer actual, UnplannedStatus status, String notes, List<Long> partnerIds) {}
    public record UpdateUnplannedRequest(Long sprintId, String name, Long handlerId, Integer estimation, Integer actual, UnplannedStatus status, String notes, List<Long> partnerIds) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    public List<UnplannedDto> listUnplanned(@PathVariable long projectId, @RequestParam(required = false) Long sprintId) throws UsecaseException {
        ResultOutput<List<UnplannedDto>> output = new ResultOutput<>();
        listUnplannedUseCase.execute(new ListUnplannedUseCase.Input(projectId, sprintId), output);
        return output.getResult();
    }

    @GetMapping("/{unplannedId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    public UnplannedDto getUnplanned(@PathVariable long projectId, @PathVariable long unplannedId) throws UsecaseException {
        ResultOutput<UnplannedDto> output = new ResultOutput<>();
        getUnplannedUseCase.execute(new GetUnplannedUseCase.Input(projectId, unplannedId), output);
        return output.getResult();
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    public ResponseEntity<UnplannedDto> createUnplanned(@PathVariable long projectId, @Valid @RequestBody CreateUnplannedRequest req) throws UsecaseException {
        ResultOutput<UnplannedDto> output = new ResultOutput<>();
        createUnplannedUseCase.execute(new CreateUnplannedUseCase.Input(projectId, req.sprintId(), req.name(), req.handlerId(), req.estimation(), req.actual(), req.status(), req.notes(), req.partnerIds()), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{unplannedId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    public UnplannedDto updateUnplanned(@PathVariable long projectId, @PathVariable long unplannedId, @Valid @RequestBody UpdateUnplannedRequest req) throws UsecaseException {
        ResultOutput<UnplannedDto> output = new ResultOutput<>();
        updateUnplannedUseCase.execute(new UpdateUnplannedUseCase.Input(projectId, unplannedId, req.sprintId(), req.name(), req.handlerId(), req.estimation(), req.actual(), req.status(), req.notes(), req.partnerIds()), output);
        return output.getResult();
    }

    @DeleteMapping("/{unplannedId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'unplanned')")
    public ResponseEntity<Void> deleteUnplanned(@PathVariable long projectId, @PathVariable long unplannedId) throws UsecaseException {
        deleteUnplannedUseCase.execute(new DeleteUnplannedUseCase.Input(projectId, unplannedId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}