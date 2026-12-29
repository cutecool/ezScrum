package com.ezscrum.report.application.usecase;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;

public class ExportStoriesCsvUseCaseImpl implements ExportStoriesCsvUseCase {

    private final ListStoriesUseCase listStoriesUseCase;

    public ExportStoriesCsvUseCaseImpl(ListStoriesUseCase listStoriesUseCase) {
        this.listStoriesUseCase = listStoriesUseCase;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<byte[]> output) throws UsecaseException {
        ResultOutput<List<StoryDto>> storiesOut = new ResultOutput<>();
        listStoriesUseCase.execute(new ListStoriesUseCase.Input(input.projectId(), null, false), storiesOut);
        List<StoryDto> stories = storiesOut.getResult();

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