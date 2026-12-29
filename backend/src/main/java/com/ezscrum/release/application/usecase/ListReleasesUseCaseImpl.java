package com.ezscrum.release.application.usecase;

import java.util.Comparator;
import java.util.List;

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
import com.ezscrum.sprint.domain.model.SprintObject;

public class ListReleasesUseCaseImpl implements ListReleasesUseCase {

    private final ReleaseDao releaseDao;
    private final SprintDao sprintDao;
    private final ProjectDao projectDao;

    public ListReleasesUseCaseImpl(ReleaseDao releaseDao, SprintDao sprintDao, ProjectDao projectDao) {
        this.releaseDao = releaseDao;
        this.sprintDao = sprintDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ReleaseDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<SprintObject> allSprints = sprintDao.getSprintsByProjectId(input.projectId());
            output.setResult(releaseDao.getReleasesByProjectId(input.projectId()).stream()
                    .sorted(Comparator.comparingLong(ReleaseObject::getReleaseId).reversed())
                    .map(r -> ReleaseSupport.toDto(r, allSprints))
                    .toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list releases: " + e.getMessage(), e);
        }
    }
}