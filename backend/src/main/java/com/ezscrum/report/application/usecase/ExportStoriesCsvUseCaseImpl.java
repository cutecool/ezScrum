package com.ezscrum.report.application.usecase;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.story.application.service.StoryService.StoryDto;

@Service
public class ExportStoriesCsvUseCaseImpl implements ExportStoriesCsvUseCase {

    private final StoryService storyService;

    public ExportStoriesCsvUseCaseImpl(StoryService storyService) {
        this.storyService = storyService;
    }

    @Override
    public void execute(Input input, ResultOutput<byte[]> output) throws UsecaseException {
        List<StoryDto> stories = storyService.listStories(input.projectId(), null, false);
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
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
        output.setResult(sb.toString().getBytes(StandardCharsets.UTF_8));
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
}