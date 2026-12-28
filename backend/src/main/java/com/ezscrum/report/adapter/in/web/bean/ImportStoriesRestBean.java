package com.ezscrum.report.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.report.application.usecase.ImportStoriesCsvUseCase.ImportStoriesResponse;
import com.ezscrum.story.adapter.in.web.bean.StoryRestBean;

public record ImportStoriesRestBean(int importedCount, List<StoryRestBean> stories) {
    public static ImportStoriesRestBean from(ImportStoriesResponse resp) {
        return new ImportStoriesRestBean(
                resp.importedCount(),
                resp.stories().stream().map(StoryRestBean::from).toList()
        );
    }
}