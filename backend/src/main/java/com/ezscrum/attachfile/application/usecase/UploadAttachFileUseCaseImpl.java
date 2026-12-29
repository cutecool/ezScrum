package com.ezscrum.attachfile.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.application.dto.AttachFileDto;
import com.ezscrum.attachfile.application.support.AttachFileSupport;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UploadAttachFileUseCaseImpl implements UploadAttachFileUseCase {

    private final AttachFileGateway attachFileGateway;
    private final ProjectGateway projectGateway;
    private final HistoryGateway historyGateway;

    public UploadAttachFileUseCaseImpl(AttachFileGateway attachFileGateway, ProjectGateway projectGateway, HistoryGateway historyGateway) {
        this.attachFileGateway = attachFileGateway;
        this.projectGateway = projectGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AttachFileDto> output) throws UsecaseException {
        ProjectObject project = ProjectSupport.requireProject(projectGateway, input.projectId());
        byte[] content = input.content();
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        long maxBytes = Math.max(1L, project.getAttachFileSize()) * 1024L * 1024L;
        if (content.length > maxBytes) {
            throw new IllegalArgumentException("File exceeds project limit of " + project.getAttachFileSize() + " MB");
        }
        String fileName = (input.fileName() != null && !input.fileName().isBlank())
                ? input.fileName()
                : "attachment.bin";
        String contentType = (input.contentType() != null && !input.contentType().isBlank())
                ? input.contentType()
                : "application/octet-stream";
        long id = attachFileGateway.createFromBytes(input.projectId(), input.issueId(), input.issueType(),
                fileName, contentType, content);
        HistorySupport.record(historyGateway, input.projectId(), input.issueId(), input.issueType(),
                HistoryType.ATTACH_FILE, fileName, input.actingAccountId());
        output.setResult(AttachFileDto.from(AttachFileSupport.requireAttachFile(attachFileGateway, input.projectId(), id)));
    }
}