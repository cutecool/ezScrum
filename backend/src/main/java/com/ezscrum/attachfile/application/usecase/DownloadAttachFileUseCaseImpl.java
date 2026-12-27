package com.ezscrum.attachfile.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDownload;
import com.ezscrum.attachfile.application.service.AttachFileService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DownloadAttachFileUseCaseImpl implements DownloadAttachFileUseCase {

    private final AttachFileService attachFileService;

    public DownloadAttachFileUseCaseImpl(AttachFileService attachFileService) {
        this.attachFileService = attachFileService;
    }

    @Override
    public void execute(Input input, ResultOutput<AttachFileDownload> output) throws UsecaseException {
        output.setResult(attachFileService.download(input.projectId(), input.attachFileId()));
    }
}