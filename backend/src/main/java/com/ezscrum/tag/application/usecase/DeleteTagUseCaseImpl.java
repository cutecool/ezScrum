package com.ezscrum.tag.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.support.TagSupport;

public class DeleteTagUseCaseImpl implements DeleteTagUseCase {

    private final TagDao tagDao;

    public DeleteTagUseCaseImpl(TagDao tagDao) {
        this.tagDao = tagDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        TagSupport.requireTag(tagDao, input.projectId(), input.tagId());
        tagDao.delete(input.tagId());
    }
}