package com.ezscrum.attachfile.application.usecase;

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UploadAttachFileUseCase extends Usecase<UploadAttachFileUseCase.Input, ResultOutput<AttachFileDto>, UsecaseException> {
    record Input(long projectId, IssueType issueType, long issueId, String fileName, String contentType, byte[] content, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}