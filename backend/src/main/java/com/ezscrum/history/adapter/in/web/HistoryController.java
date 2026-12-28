package com.ezscrum.history.adapter.in.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.history.adapter.in.web.bean.HistoryRestBean;
import com.ezscrum.history.application.service.HistoryService.HistoryDto;
import com.ezscrum.history.application.usecase.GetIssueHistoriesUseCase;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/histories")
@Tag(name = "Histories", description = "Formatted issue history logs (filters UNKNOWN/empty entries and translates legacy status codes)")
public class HistoryController {

    @Autowired private GetIssueHistoriesUseCase getIssueHistoriesUseCase;

    @GetMapping
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public ApiResponseRestBean<List<HistoryRestBean>> getHistories(@PathVariable long projectId,
                                                                   @RequestParam IssueType issueType,
                                                                   @RequestParam long issueId) throws UsecaseException {
        ResultOutput<List<HistoryDto>> output = new ResultOutput<>();
        getIssueHistoriesUseCase.execute(new GetIssueHistoriesUseCase.Input(projectId, issueType, issueId), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(HistoryRestBean::from).toList());
    }
}