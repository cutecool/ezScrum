package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.report.application.usecase.ImportStoriesCsvUseCase.ImportStoriesResponse;
import com.ezscrum.story.adapter.in.web.bean.StoryRestBean;

public record ImportStoriesRestBean(
        @JsonProperty("ImportedCount") int importedCount,
        @JsonProperty("Stories") List<StoryRestBean> stories
) {
    public static ImportStoriesRestBean from(ImportStoriesResponse resp) {
        return new ImportStoriesRestBean(
                resp.importedCount(),
                resp.stories().stream().map(StoryRestBean::from).toList()
        );
    }
}