package com.ezscrum.tag.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.dto.TagDto;
import com.ezscrum.tag.application.support.TagSupport;
import com.ezscrum.tag.domain.model.TagObject;

public class CreateTagUseCaseImpl implements CreateTagUseCase {

    private final TagDao tagDao;
    private final ProjectDao projectDao;

    public CreateTagUseCaseImpl(TagDao tagDao, ProjectDao projectDao) {
        this.tagDao = tagDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TagDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        String trimmed = input.name().trim();
        try {
            if (tagDao.getTagByNameInSpecificProject(input.projectId(), trimmed) != null) {
                throw new ConflictException("Tag already exists in project: " + trimmed);
            }
            TagObject tag = new TagObject().setProjectId(input.projectId()).setName(trimmed);
            long id = tagDao.create(tag);
            output.setResult(TagDto.from(TagSupport.requireTag(tagDao, input.projectId(), id)));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create tag: " + e.getMessage(), e);
        }
    }
}