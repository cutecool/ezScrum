package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;

public class GetReleaseUseCaseImpl implements GetReleaseUseCase {

    private final ReleaseDao releaseDao;
    private final SprintDao sprintDao;

    public GetReleaseUseCaseImpl(ReleaseDao releaseDao, SprintDao sprintDao) {
        this.releaseDao = releaseDao;
        this.sprintDao = sprintDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        output.setResult(ReleaseSupport.loadReleaseDto(releaseDao, sprintDao, input.projectId(), input.releaseId()));
    }
}