package com.ezscrum.attachfile.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.attachfile.application.service.AttachFileService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UploadAttachFileUseCaseImpl implements UploadAttachFileUseCase {

    private final AttachFileService attachFileService;

    public UploadAttachFileUseCaseImpl(AttachFileService attachFileService) {
        this.attachFileService = attachFileService;
    }

    @Override
    public void execute(Input input, ResultOutput<AttachFileDto> output) throws UsecaseException {
        output.setResult(attachFileService.upload(input.projectId(), input.issueType(), input.issueId(), input.fileName(), input.contentType(), input.content(), input.actingAccountId()));
    }
}