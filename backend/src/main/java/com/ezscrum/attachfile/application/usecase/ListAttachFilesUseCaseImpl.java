package com.ezscrum.attachfile.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.application.dto.AttachFileDto;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;

public class ListAttachFilesUseCaseImpl implements ListAttachFilesUseCase {

    private final AttachFileGateway attachFileGateway;
    private final ProjectGateway projectGateway;

    public ListAttachFilesUseCaseImpl(AttachFileGateway attachFileGateway, ProjectGateway projectGateway) {
        this.attachFileGateway = attachFileGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<AttachFileDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<AttachFileObject> files = switch (input.issueType()) {
                case STORY -> attachFileGateway.getAttachFilesByStoryId(input.issueId());
                case TASK -> attachFileGateway.getAttachFilesByTaskId(input.issueId());
                default -> List.of();
            };
            output.setResult(files.stream()
                    .filter(af -> af.getProjectId() == input.projectId())
                    .map(AttachFileDto::from)
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list attach files: " + e.getMessage(), e);
        }
    }
}