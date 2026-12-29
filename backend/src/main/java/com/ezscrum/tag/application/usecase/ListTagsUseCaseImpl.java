package com.ezscrum.tag.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.dto.TagDto;

public class ListTagsUseCaseImpl implements ListTagsUseCase {

    private final TagDao tagDao;
    private final ProjectDao projectDao;

    public ListTagsUseCaseImpl(TagDao tagDao, ProjectDao projectDao) {
        this.tagDao = tagDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<TagDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            output.setResult(tagDao.getTagsOfProject(input.projectId()).stream().map(TagDto::from).toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list tags: " + e.getMessage(), e);
        }
    }
}