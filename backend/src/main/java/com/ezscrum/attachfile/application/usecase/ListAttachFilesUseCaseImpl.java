package com.ezscrum.attachfile.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.attachfile.application.dto.AttachFileDto;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;

public class ListAttachFilesUseCaseImpl implements ListAttachFilesUseCase {

    private final AttachFileDao attachFileDao;
    private final ProjectDao projectDao;

    public ListAttachFilesUseCaseImpl(AttachFileDao attachFileDao, ProjectDao projectDao) {
        this.attachFileDao = attachFileDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<AttachFileDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<AttachFileObject> files = switch (input.issueType()) {
                case STORY -> attachFileDao.getAttachFilesByStoryId(input.issueId());
                case TASK -> attachFileDao.getAttachFilesByTaskId(input.issueId());
                default -> List.of();
            };
            output.setResult(files.stream()
                    .filter(af -> af.getProjectId() == input.projectId())
                    .map(AttachFileDto::from)
                    .toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list attach files: " + e.getMessage(), e);
        }
    }
}