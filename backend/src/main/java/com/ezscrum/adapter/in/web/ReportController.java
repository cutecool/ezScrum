package com.ezscrum.adapter.in.web;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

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
import com.ezscrum.application.service.ReportService;
import com.ezscrum.application.service.ReportService.BurndownReportDto;
import com.ezscrum.application.service.ReportService.ReleaseBurndownReportDto;
import com.ezscrum.application.service.ReportService.RemainingWorkSummaryDto;
import com.ezscrum.application.service.ReportService.ScheduleReportDto;
import com.ezscrum.application.service.StoryService;
import com.ezscrum.application.service.StoryService.StoryDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/reports")
@Tag(name = "Reports & Export", description = "Burndown charts, Remaining Work, Schedule reports, and Story CSV import/export")
public class ReportController {

    private final ReportService reportService;
    private final StoryService storyService;

    public ReportController(ReportService reportService, StoryService storyService) {
        this.reportService = reportService;
        this.storyService = storyService;
    }

    public record ImportStoriesResponse(int importedCount, List<StoryDto> stories) {
    }

    @GetMapping("/burndown")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report') or @ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Get daily ideal vs. real burndown chart data for a sprint (type=story|task)")
    public BurndownReportDto getBurndown(@PathVariable long projectId,
                                         @RequestParam(required = false) Long sprintId,
                                         @RequestParam(defaultValue = "story") String type) {
        return reportService.getBurndownReport(projectId, sprintId, type);
    }

    @GetMapping("/release-burndown")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report') or @ezAuth.hasProjectPermission(#projectId, 'releasePlan')")
    @Operation(summary = "Get release-level ideal vs. real story points burndown chart data across sprints")
    public ReleaseBurndownReportDto getReleaseBurndown(@PathVariable long projectId,
                                                       @RequestParam long releaseId) {
        return reportService.getReleaseBurndownReport(projectId, releaseId);
    }

    @GetMapping("/remaining-work")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report')")
    @Operation(summary = "Get Remaining Work report summary (category=story|task|unplanned)")
    public RemainingWorkSummaryDto getRemainingWork(@PathVariable long projectId,
                                                    @RequestParam(required = false) Long sprintId,
                                                    @RequestParam(defaultValue = "story") String category) {
        return reportService.getRemainingWorkReport(projectId, sprintId, category);
    }

    @GetMapping("/schedule")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report')")
    @Operation(summary = "Get Schedule report for a sprint")
    public ScheduleReportDto getSchedule(@PathVariable long projectId,
                                         @RequestParam(required = false) Long sprintId) {
        return reportService.getScheduleReport(projectId, sprintId);
    }

    @GetMapping(value = "/stories/export", produces = "text/csv;charset=UTF-8")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog') or @ezAuth.hasProjectPermission(#projectId, 'report')")
    @Operation(summary = "Export project stories as UTF-8 CSV (Excel compatible)")
    public ResponseEntity<byte[]> exportStoriesCsv(@PathVariable long projectId) {
        List<StoryDto> stories = storyService.listStories(projectId, null, false);
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM for Excel
        sb.append("StoryId,Name,Status,Estimate,Importance,Value,SprintId,Notes,HowToDemo\r\n");
        for (StoryDto s : stories) {
            sb.append(s.storyId()).append(',')
                    .append(csvEscape(s.name())).append(',')
                    .append(csvEscape(s.statusLabel())).append(',')
                    .append(s.estimate()).append(',')
                    .append(s.importance()).append(',')
                    .append(s.value()).append(',')
                    .append(s.sprintId() != null ? s.sprintId() : "").append(',')
                    .append(csvEscape(s.notes())).append(',')
                    .append(csvEscape(s.howToDemo())).append("\r\n");
        }
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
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
    @Operation(summary = "Import stories from a UTF-8 CSV file (columns: Name,Estimate,Importance,Value,Notes,HowToDemo)")
    public ImportStoriesResponse importStoriesCsv(@PathVariable long projectId,
                                                  @RequestPart("file") MultipartFile file,
                                                  @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("CSV file must not be empty");
        }
        String text;
        try {
            text = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to read CSV file: " + e.getMessage(), e);
        }
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        String[] lines = text.split("\\r?\\n");
        List<StoryDto> created = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            if (i == 0 && line.toLowerCase().startsWith("name,")) {
                continue;
            }
            List<String> cols = parseCsvLine(line);
            if (cols.isEmpty() || cols.get(0).isBlank()) {
                continue;
            }
            String name = cols.get(0).trim();
            int estimate = cols.size() > 1 ? parseIntOr(cols.get(1), 0) : 0;
            int importance = cols.size() > 2 ? parseIntOr(cols.get(2), 0) : 0;
            int value = cols.size() > 3 ? parseIntOr(cols.get(3), 0) : 0;
            String notes = cols.size() > 4 ? cols.get(4) : "";
            String howToDemo = cols.size() > 5 ? cols.get(5) : "";
            created.add(storyService.createStory(projectId, name, estimate, importance, value,
                    notes, howToDemo, null, null, principal.getAccountId()));
        }
        return new ImportStoriesResponse(created.size(), created);
    }

    private static String csvEscape(String raw) {
        if (raw == null) {
            return "";
        }
        if (raw.contains(",") || raw.contains("\"") || raw.contains("\n") || raw.contains("\r")) {
            return "\"" + raw.replace("\"", "\"\"") + "\"";
        }
        return raw;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> cols = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                cols.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        cols.add(cur.toString());
        return cols;
    }

    private static int parseIntOr(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
