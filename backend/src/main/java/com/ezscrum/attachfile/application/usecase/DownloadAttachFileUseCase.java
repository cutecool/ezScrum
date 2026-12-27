package com.ezscrum.attachfile.application.usecase;

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDownload;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DownloadAttachFileUseCase extends Usecase<DownloadAttachFileUseCase.Input, ResultOutput<AttachFileDownload>, UsecaseException> {
    record Input(long projectId, long attachFileId) implements com.ezscrum.shared.application.usecase.Input {}
}