package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;

public class CreateReleaseUseCaseImpl implements CreateReleaseUseCase {

    private final ReleaseDao releaseDao;
    private final SprintDao sprintDao;
    private final ProjectDao projectDao;

    public CreateReleaseUseCaseImpl(ReleaseDao releaseDao, SprintDao sprintDao, ProjectDao projectDao) {
        this.releaseDao = releaseDao;
        this.sprintDao = sprintDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        ReleaseObject release = new ReleaseObject()
                .setProjectId(input.projectId())
                .setName(input.name().trim())
                .setDescription(input.description() != null ? input.description().trim() : "")
                .setStartDate(ReleaseSupport.normalizeDateString(input.startDate()))
                .setDueDate(ReleaseSupport.normalizeDateString(input.dueDate()));
        try {
            long id = releaseDao.create(release);
            output.setResult(ReleaseSupport.loadReleaseDto(releaseDao, sprintDao, input.projectId(), id));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create release: " + e.getMessage(), e);
        }
    }
}