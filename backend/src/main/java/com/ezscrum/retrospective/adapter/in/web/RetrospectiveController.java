package com.ezscrum.retrospective.adapter.in.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.ezscrum.retrospective.adapter.in.web.bean.RetrospectiveRestBean;
import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.retrospective.application.usecase.CreateRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.DeleteRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.GetRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.ListRetrospectivesUseCase;
import com.ezscrum.retrospective.application.usecase.UpdateRetrospectiveUseCase;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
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

    @Autowired private ListRetrospectivesUseCase listRetrospectivesUseCase;
    @Autowired private GetRetrospectiveUseCase getRetrospectiveUseCase;
    @Autowired private CreateRetrospectiveUseCase createRetrospectiveUseCase;
    @Autowired private UpdateRetrospectiveUseCase updateRetrospectiveUseCase;
    @Autowired private DeleteRetrospectiveUseCase deleteRetrospectiveUseCase;

    public record CreateRetrospectiveRequest(long sprintId, @NotBlank(message = "name is required") String name, String description, String type, String status) {}
    public record UpdateRetrospectiveRequest(Long sprintId, String name, String description, String type, String status) {}

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ApiResponseRestBean<List<RetrospectiveRestBean>> listRetrospectives(@PathVariable long projectId, @RequestParam(required = false) Long sprintId) throws UsecaseException {
        ResultOutput<List<RetrospectiveDto>> output = new ResultOutput<>();
        listRetrospectivesUseCase.execute(new ListRetrospectivesUseCase.Input(projectId, sprintId), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(RetrospectiveRestBean::from).toList());
    }

    @GetMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ApiResponseRestBean<RetrospectiveRestBean> getRetrospective(@PathVariable long projectId, @PathVariable long retroId) throws UsecaseException {
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        getRetrospectiveUseCase.execute(new GetRetrospectiveUseCase.Input(projectId, retroId), output);
        return ApiResponseRestBean.ok(RetrospectiveRestBean.from(output.getResult()));
    }

    @PostMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ResponseEntity<ApiResponseRestBean<RetrospectiveRestBean>> createRetrospective(@PathVariable long projectId, @Valid @RequestBody CreateRetrospectiveRequest req) throws UsecaseException {
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        createRetrospectiveUseCase.execute(new CreateRetrospectiveUseCase.Input(projectId, req.sprintId(), req.name(), req.description(), req.type(), req.status()), output);
        RetrospectiveRestBean bean = RetrospectiveRestBean.from(output.getResult());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseRestBean.created(bean, bean.id()));
    }

    @PutMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ApiResponseRestBean<RetrospectiveRestBean> updateRetrospective(@PathVariable long projectId, @PathVariable long retroId, @Valid @RequestBody UpdateRetrospectiveRequest req) throws UsecaseException {
        ResultOutput<RetrospectiveDto> output = new ResultOutput<>();
        updateRetrospectiveUseCase.execute(new UpdateRetrospectiveUseCase.Input(projectId, retroId, req.sprintId(), req.name(), req.description(), req.type(), req.status()), output);
        return ApiResponseRestBean.ok(RetrospectiveRestBean.from(output.getResult()));
    }

    @DeleteMapping("/{retroId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'retrospective')")
    public ResponseEntity<Void> deleteRetrospective(@PathVariable long projectId, @PathVariable long retroId) throws UsecaseException {
        deleteRetrospectiveUseCase.execute(new DeleteRetrospectiveUseCase.Input(projectId, retroId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}