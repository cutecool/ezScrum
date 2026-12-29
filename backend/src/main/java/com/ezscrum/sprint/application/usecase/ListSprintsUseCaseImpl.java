package com.ezscrum.sprint.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;

public class ListSprintsUseCaseImpl implements ListSprintsUseCase {

    private final SprintDao sprintDao;
    private final ReleaseDao releaseDao;
    private final ProjectDao projectDao;

    public ListSprintsUseCaseImpl(SprintDao sprintDao, ReleaseDao releaseDao, ProjectDao projectDao) {
        this.sprintDao = sprintDao;
        this.releaseDao = releaseDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<SprintDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<ReleaseObject> releases = releaseDao.getReleasesByProjectId(input.projectId());
            output.setResult(sprintDao.getSprintsByProjectId(input.projectId()).stream()
                    .sorted(Comparator.comparingLong(SprintObject::getSprintId).reversed()
                            .thenComparing(Comparator.comparingLong(SprintObject::getId).reversed()))
                    .map(s -> SprintSupport.toSummaryDto(s, releases, null, null, false))
                    .toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list sprints: " + e.getMessage(), e);
        }
    }
}