package com.ezscrum.report.adapter.in.web;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.report.adapter.in.web.bean.BurndownReportRestBean;
import com.ezscrum.report.adapter.in.web.bean.ImportStoriesRestBean;
import com.ezscrum.report.adapter.in.web.bean.ReleaseBurndownReportRestBean;
import com.ezscrum.report.adapter.in.web.bean.RemainingWorkSummaryRestBean;
import com.ezscrum.report.adapter.in.web.bean.ScheduleReportRestBean;
import com.ezscrum.report.application.service.ReportService.BurndownReportDto;
import com.ezscrum.report.application.service.ReportService.ReleaseBurndownReportDto;
import com.ezscrum.report.application.service.ReportService.RemainingWorkSummaryDto;
import com.ezscrum.report.application.service.ReportService.ScheduleReportDto;
import com.ezscrum.report.application.usecase.ExportStoriesCsvUseCase;
import com.ezscrum.report.application.usecase.GetBurndownReportUseCase;
import com.ezscrum.report.application.usecase.GetReleaseBurndownReportUseCase;
import com.ezscrum.report.application.usecase.GetRemainingWorkReportUseCase;
import com.ezscrum.report.application.usecase.GetScheduleReportUseCase;
import com.ezscrum.report.application.usecase.ImportStoriesCsvUseCase;
import com.ezscrum.report.application.usecase.ImportStoriesCsvUseCase.ImportStoriesResponse;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/reports")
@Tag(name = "Reports & Export", description = "Burndown charts, Remaining Work, Schedule reports, and Story CSV import/export")
public class ReportController {

    @Autowired private GetBurndownReportUseCase getBurndownReportUseCase;
    @Autowired private GetReleaseBurndownReportUseCase getReleaseBurndownReportUseCase;
    @Autowired private GetRemainingWorkReportUseCase getRemainingWorkReportUseCase;
    @Autowired private GetScheduleReportUseCase getScheduleReportUseCase;
    @Autowired private ExportStoriesCsvUseCase exportStoriesCsvUseCase;
    @Autowired private ImportStoriesCsvUseCase importStoriesCsvUseCase;

    @GetMapping("/burndown")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public ApiResponseRestBean<BurndownReportRestBean> getBurndown(@PathVariable long projectId, @RequestParam(required = false) Long sprintId, @RequestParam(defaultValue = "story") String type) throws UsecaseException {
        ResultOutput<BurndownReportDto> output = new ResultOutput<>();
        getBurndownReportUseCase.execute(new GetBurndownReportUseCase.Input(projectId, sprintId, type), output);
        return ApiResponseRestBean.ok(BurndownReportRestBean.from(output.getResult()));
    }

    @GetMapping("/release-burndown")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report') or @ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    public ApiResponseRestBean<ReleaseBurndownReportRestBean> getReleaseBurndown(@PathVariable long projectId, @RequestParam long releaseId) throws UsecaseException {
        ResultOutput<ReleaseBurndownReportDto> output = new ResultOutput<>();
        getReleaseBurndownReportUseCase.execute(new GetReleaseBurndownReportUseCase.Input(projectId, releaseId), output);
        return ApiResponseRestBean.ok(ReleaseBurndownReportRestBean.from(output.getResult()));
    }

    @GetMapping("/remaining-work")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report')")
    public ApiResponseRestBean<RemainingWorkSummaryRestBean> getRemainingWork(@PathVariable long projectId, @RequestParam(required = false) Long sprintId, @RequestParam(defaultValue = "story") String category) throws UsecaseException {
        ResultOutput<RemainingWorkSummaryDto> output = new ResultOutput<>();
        getRemainingWorkReportUseCase.execute(new GetRemainingWorkReportUseCase.Input(projectId, sprintId, category), output);
        return ApiResponseRestBean.ok(RemainingWorkSummaryRestBean.from(output.getResult()));
    }

    @GetMapping("/schedule")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report')")
    public ApiResponseRestBean<ScheduleReportRestBean> getSchedule(@PathVariable long projectId, @RequestParam(required = false) Long sprintId) throws UsecaseException {
        ResultOutput<ScheduleReportDto> output = new ResultOutput<>();
        getScheduleReportUseCase.execute(new GetScheduleReportUseCase.Input(projectId, sprintId), output);
        return ApiResponseRestBean.ok(ScheduleReportRestBean.from(output.getResult()));
    }

    @GetMapping(value = "/stories/export", produces = "text/csv;charset=UTF-8")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'report')")
    public ResponseEntity<byte[]> exportStoriesCsv(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<byte[]> output = new ResultOutput<>();
        exportStoriesCsvUseCase.execute(new ExportStoriesCsvUseCase.Input(projectId), output);
        byte[] bytes = output.getResult();
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("stories-project-" + projectId + ".csv", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentLength(bytes.length)
                .body(bytes);
    }

    @PostMapping(value = "/stories/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    public ApiResponseRestBean<ImportStoriesRestBean> importStoriesCsv(@PathVariable long projectId, @RequestPart("file") MultipartFile file, @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("CSV file must not be empty");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to read CSV file: " + e.getMessage(), e);
        }
        ResultOutput<ImportStoriesResponse> output = new ResultOutput<>();
        importStoriesCsvUseCase.execute(new ImportStoriesCsvUseCase.Input(projectId, bytes, principal.getAccountId()), output);
        return ApiResponseRestBean.ok(ImportStoriesRestBean.from(output.getResult()));
    }
}