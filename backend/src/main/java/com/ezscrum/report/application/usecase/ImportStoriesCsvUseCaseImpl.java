package com.ezscrum.report.application.usecase;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.exception.InvalidInputException;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.usecase.CreateStoryUseCase;

public class ImportStoriesCsvUseCaseImpl implements ImportStoriesCsvUseCase {

    private final CreateStoryUseCase createStoryUseCase;

    public ImportStoriesCsvUseCaseImpl(CreateStoryUseCase createStoryUseCase) {
        this.createStoryUseCase = createStoryUseCase;
    }

    @Override
    @Transactional(rollbackFor = UsecaseException.class)
    public void execute(Input input, ResultOutput<ImportStoriesResponse> output) throws UsecaseException {
        if (input.csvBytes() == null || input.csvBytes().length == 0) {
            throw new InvalidInputException("CSV file must not be empty");
        }
        String text = new String(input.csvBytes(), StandardCharsets.UTF_8);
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
            ResultOutput<StoryDto> storyOut = new ResultOutput<>();
            createStoryUseCase.execute(new CreateStoryUseCase.Input(
                    input.projectId(), name, estimate, importance, value,
                    notes, howToDemo, null, null, input.actingAccountId()), storyOut);
            created.add(storyOut.getResult());
        }
        output.setResult(new ImportStoriesResponse(created.size(), created));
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