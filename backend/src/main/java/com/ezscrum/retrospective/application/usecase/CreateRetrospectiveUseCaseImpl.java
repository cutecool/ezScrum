package com.ezscrum.retrospective.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveDao;
import com.ezscrum.retrospective.application.dto.RetrospectiveDto;
import com.ezscrum.retrospective.application.support.RetrospectiveSupport;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;

public class CreateRetrospectiveUseCaseImpl implements CreateRetrospectiveUseCase {

    private final RetrospectiveDao retrospectiveDao;
    private final ProjectDao projectDao;

    public CreateRetrospectiveUseCaseImpl(RetrospectiveDao retrospectiveDao, ProjectDao projectDao) {
        this.retrospectiveDao = retrospectiveDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<RetrospectiveDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        RetrospectiveObject obj = new RetrospectiveObject()
                .setProjectId(input.projectId())
                .setSprintId(Math.max(0L, input.sprintId()))
                .setName(input.name().trim())
                .setDescription(input.description() != null ? input.description() : "")
                .setType(input.type() != null && !input.type().isBlank() ? input.type().trim() : "Good")
                .setStatus(input.status() != null && !input.status().isBlank() ? input.status().trim() : "new");
        try {
            long id = retrospectiveDao.create(obj);
            output.setResult(RetrospectiveDto.from(
                    RetrospectiveSupport.requireRetrospective(retrospectiveDao, input.projectId(), id)));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create retrospective: " + e.getMessage(), e);
        }
    }
}