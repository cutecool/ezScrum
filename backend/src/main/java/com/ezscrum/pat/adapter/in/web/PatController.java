package com.ezscrum.pat.adapter.in.web;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.pat.adapter.in.web.bean.CreatedPatRestBean;
import com.ezscrum.pat.adapter.in.web.bean.PatRestBean;
import com.ezscrum.pat.application.dto.CreatedPatDto;
import com.ezscrum.pat.application.dto.PatDto;
import com.ezscrum.pat.application.usecase.CreatePatUseCase;
import com.ezscrum.pat.application.usecase.ListPatsUseCase;
import com.ezscrum.pat.application.usecase.RevokePatUseCase;
import com.ezscrum.pat.domain.enums.PatScope;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/pats")
@Tag(name = "Personal Access Tokens", description = "Manage Personal Access Tokens (PAT) for MCP and API automation")
public class PatController {

    @Autowired
    private CreatePatUseCase createPatUseCase;

    @Autowired
    private ListPatsUseCase listPatsUseCase;

    @Autowired
    private RevokePatUseCase revokePatUseCase;

    public record CreatePatRequest(
            @NotBlank(message = "name is required") String name,
            String scope,
            Integer expiresInDays
    ) {
    }

    @GetMapping
    public ResponseEntity<ApiResponseRestBean<List<PatRestBean>>> listPats(
            @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<List<PatDto>> output = new ResultOutput<>();
        listPatsUseCase.execute(new ListPatsUseCase.Input(principal.getAccountId()), output);
        return ResponseEntity.ok(ApiResponseRestBean.ok(
                output.getResult().stream().map(PatRestBean::from).toList()));
    }

    @PostMapping
    public ResponseEntity<ApiResponseRestBean<CreatedPatRestBean>> createPat(
            @AuthenticationPrincipal EzScrumUserPrincipal principal,
            @Valid @RequestBody CreatePatRequest req) throws UsecaseException {
        PatScope scope = PatScope.parse(req.scope());
        ResultOutput<CreatedPatDto> output = new ResultOutput<>();
        createPatUseCase.execute(
                new CreatePatUseCase.Input(principal.getAccountId(), req.name(), scope, req.expiresInDays()),
                output);
        CreatedPatRestBean bean = CreatedPatRestBean.from(output.getResult());
        URI location = URI.create("/api/v1/pats/" + bean.token().id());
        return ResponseEntity.created(location).body(ApiResponseRestBean.created(bean, location.toString()));
    }

    @DeleteMapping("/{patId}")
    public ResponseEntity<Void> revokePat(
            @AuthenticationPrincipal EzScrumUserPrincipal principal,
            @PathVariable long patId) throws UsecaseException {
        revokePatUseCase.execute(
                new RevokePatUseCase.Input(patId, principal.getAccountId(), principal.isSystemAdmin()),
                VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}