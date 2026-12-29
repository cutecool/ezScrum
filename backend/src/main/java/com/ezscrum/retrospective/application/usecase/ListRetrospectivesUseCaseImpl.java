package com.ezscrum.retrospective.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveDao;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;

public class ListRetrospectivesUseCaseImpl implements ListRetrospectivesUseCase {

    private final RetrospectiveDao retrospectiveDao;
    private final ProjectDao projectDao;

    public ListRetrospectivesUseCaseImpl(RetrospectiveDao retrospectiveDao, ProjectDao projectDao) {
        this.retrospectiveDao = retrospectiveDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<RetrospectiveDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<RetrospectiveObject> list = (input.sprintId() != null && input.sprintId() > 0)
                    ? retrospectiveDao.getRetrospectivesBySprintId(input.sprintId()).stream()
                            .filter(r -> r.getProjectId() == input.projectId())
                            .toList()
                    : retrospectiveDao.getRetrospectivesByProjectId(input.projectId());
            output.setResult(list.stream().map(RetrospectiveDto::from).toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list retrospectives: " + e.getMessage(), e);
        }
    }
}