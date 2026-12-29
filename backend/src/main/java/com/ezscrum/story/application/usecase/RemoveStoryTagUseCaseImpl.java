package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.tag.adapter.out.persistence.TagDao;

public class RemoveStoryTagUseCaseImpl implements RemoveStoryTagUseCase {

    private final StoryDao storyDao;
    private final TagDao tagDao;
    private final AttachFileDao attachFileDao;

    public RemoveStoryTagUseCaseImpl(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao) {
        this.storyDao = storyDao;
        this.tagDao = tagDao;
        this.attachFileDao = attachFileDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        StorySupport.requireStory(storyDao, input.projectId(), input.storyId());
        tagDao.removeTagFromStory(input.storyId(), input.tagId());
        output.setResult(StorySupport.loadStoryDto(storyDao, tagDao, attachFileDao, input.projectId(), input.storyId()));
    }
}