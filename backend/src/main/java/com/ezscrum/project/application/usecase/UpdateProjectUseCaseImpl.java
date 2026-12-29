package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateProjectUseCaseImpl implements UpdateProjectUseCase {

    private final ProjectDao projectDao;

    public UpdateProjectUseCaseImpl(ProjectDao projectDao) {
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        ProjectObject existing = ProjectSupport.requireProject(projectDao, input.projectId());
        if (input.comment() != null) {
            existing.setComment(input.comment().trim());
        }
        if (input.manager() != null) {
            existing.setManager(input.manager().trim());
        }
        if (input.attachFileSize() != null && input.attachFileSize() > 0) {
            existing.setAttachFileSize(input.attachFileSize());
        }
        projectDao.update(existing);
        output.setResult(ProjectDto.from(ProjectSupport.requireProject(projectDao, input.projectId())));
    }
}