package com.ezscrum.attachfile.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.application.dto.AttachFileDownload;
import com.ezscrum.attachfile.application.support.AttachFileSupport;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public class DownloadAttachFileUseCaseImpl implements DownloadAttachFileUseCase {

    private final AttachFileGateway attachFileGateway;

    public DownloadAttachFileUseCaseImpl(AttachFileGateway attachFileGateway) {
        this.attachFileGateway = attachFileGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<AttachFileDownload> output) throws UsecaseException {
        AttachFileObject meta = AttachFileSupport.requireAttachFile(attachFileGateway, input.projectId(), input.attachFileId());
        byte[] bytes = attachFileGateway.getContentBytes(input.attachFileId());
        if (bytes == null) {
            throw new ResourceNotFoundException("Attach file content not found: " + input.attachFileId());
        }
        String contentType = (meta.getContentType() != null && !meta.getContentType().isBlank())
                ? meta.getContentType()
                : "application/octet-stream";
        output.setResult(new AttachFileDownload(meta.getFileName(), contentType, bytes));
    }
}