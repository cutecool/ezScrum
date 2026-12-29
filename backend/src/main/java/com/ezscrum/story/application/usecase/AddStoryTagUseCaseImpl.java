package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.support.TagSupport;

public class AddStoryTagUseCaseImpl implements AddStoryTagUseCase {

    private final StoryDao storyDao;
    private final TagDao tagDao;
    private final AttachFileDao attachFileDao;

    public AddStoryTagUseCaseImpl(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao) {
        this.storyDao = storyDao;
        this.tagDao = tagDao;
        this.attachFileDao = attachFileDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        StorySupport.requireStory(storyDao, input.projectId(), input.storyId());
        TagSupport.requireTag(tagDao, input.projectId(), input.tagId());
        try {
            boolean alreadyTagged = tagDao.getTagsOfStory(input.storyId()).stream()
                    .anyMatch(t -> t.getObjectId() == input.tagId());
            if (!alreadyTagged) {
                tagDao.addTagToStory(input.storyId(), input.tagId(), input.projectId());
            }
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to attach tag: " + e.getMessage(), e);
        }
        output.setResult(StorySupport.loadStoryDto(storyDao, tagDao, attachFileDao, input.projectId(), input.storyId()));
    }
}