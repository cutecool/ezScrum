package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;

public class UpdateReleaseUseCaseImpl implements UpdateReleaseUseCase {

    private final ReleaseDao releaseDao;
    private final SprintDao sprintDao;

    public UpdateReleaseUseCaseImpl(ReleaseDao releaseDao, SprintDao sprintDao) {
        this.releaseDao = releaseDao;
        this.sprintDao = sprintDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        ReleaseObject existing = ReleaseSupport.requireRelease(releaseDao, input.projectId(), input.releaseId());
        if (input.name() != null && !input.name().isBlank()) {
            existing.setName(input.name().trim());
        }
        if (input.description() != null) {
            existing.setDescription(input.description().trim());
        }
        if (input.startDate() != null && !input.startDate().isBlank()) {
            existing.setStartDate(ReleaseSupport.normalizeDateString(input.startDate()));
        }
        if (input.dueDate() != null && !input.dueDate().isBlank()) {
            existing.setDueDate(ReleaseSupport.normalizeDateString(input.dueDate()));
        }
        releaseDao.update(existing);
        output.setResult(ReleaseSupport.loadReleaseDto(releaseDao, sprintDao, input.projectId(), input.releaseId()));
    }
}