package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteReleaseUseCaseImpl implements DeleteReleaseUseCase {

    private final ReleaseDao releaseDao;

    public DeleteReleaseUseCaseImpl(ReleaseDao releaseDao) {
        this.releaseDao = releaseDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        ReleaseSupport.requireRelease(releaseDao, input.projectId(), input.releaseId());
        releaseDao.delete(input.releaseId());
    }
}