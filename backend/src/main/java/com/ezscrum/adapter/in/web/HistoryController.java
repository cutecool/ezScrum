package com.ezscrum.adapter.in.web;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.domain.enums.IssueType;
import com.ezscrum.application.service.HistoryService;
import com.ezscrum.application.service.HistoryService.HistoryDto;
import com.ezscrum.application.service.StoryService;
import com.ezscrum.application.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/histories")
@Tag(name = "Histories", description = "Formatted issue history logs (filters UNKNOWN/empty entries and translates legacy status codes)")
public class HistoryController {

    private final HistoryService historyService;
    private final StoryService storyService;
    private final TaskService taskService;

    public HistoryController(HistoryService historyService,
                             StoryService storyService,
                             TaskService taskService) {
        this.historyService = historyService;
        this.storyService = storyService;
        this.taskService = taskService;
    }

    @GetMapping
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "Get formatted history records for a story or task")
    public List<HistoryDto> getHistories(@PathVariable long projectId,
                                         @RequestParam IssueType issueType,
                                         @RequestParam long issueId) {
        if (issueType == IssueType.STORY) {
            storyService.requireStory(projectId, issueId);
        } else if (issueType == IssueType.TASK) {
            taskService.requireTask(projectId, issueId);
        }
        return historyService.getHistories(issueId, issueType);
    }
}
