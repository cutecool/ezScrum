package com.ezscrum.mcp.adapter.in.mcp;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.stereotype.Component;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;

/**
 * Reusable Scrum prompts exposed via Spring AI MCP Server.
 */
@Component
public class EzScrumMcpPrompts {

    @McpPrompt(
            name = "daily_standup_summary",
            description = "Generate a Daily Scrum standup summary from the current TaskBoard and Burndown data.")
    public GetPromptResult dailyStandupSummary(
            @McpArg(name = "projectId", description = "Target ezScrum project ID", required = true) String projectId) {
        String text = """
                Please prepare a concise Daily Standup summary for ezScrum project #%s:
                1. Call `get_current_sprint` and `get_taskboard` for projectId=%s.
                2. Call `get_burndown_data` (type='task') for projectId=%s to check sprint pace.
                3. Summarize:
                   - Completed tasks (Done)
                   - In-progress tasks (Checked Out) grouped by handler
                   - Unassigned / Not Checked Out tasks and potential blockers or burndown deviation.
                """.formatted(projectId, projectId, projectId);
        return new GetPromptResult(
                "Daily Standup Summary for project #" + projectId,
                List.of(new PromptMessage(Role.USER, new TextContent(text))));
    }

    @McpPrompt(
            name = "sprint_review_report",
            description = "Generate a Sprint Review report summarizing delivered stories, burndown, and retrospective highlights.")
    public GetPromptResult sprintReviewReport(
            @McpArg(name = "projectId", description = "Target ezScrum project ID", required = true) String projectId) {
        String text = """
                Please prepare a Sprint Review report for ezScrum project #%s:
                1. Call `get_current_sprint` for projectId=%s to get sprint goal, dates, and story/task point totals.
                2. Call `search_stories` for that sprint to list completed vs incomplete stories.
                3. Call `get_burndown_data` (type='story') for projectId=%s to evaluate velocity and completion trend.
                4. Output a structured Markdown Sprint Review report with Goal Achievement, Delivered Stories, Carry-over Items, and Suggested Retrospective Topics.
                """.formatted(projectId, projectId, projectId);
        return new GetPromptResult(
                "Sprint Review Report for project #" + projectId,
                List.of(new PromptMessage(Role.USER, new TextContent(text))));
    }
}