package com.ezscrum.attachfile.application.usecase;

import java.util.List;
import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListAttachFilesUseCase extends Usecase<ListAttachFilesUseCase.Input, ResultOutput<List<AttachFileDto>>, UsecaseException> {
    record Input(long projectId, IssueType issueType, long issueId) implements com.ezscrum.shared.application.usecase.Input {}
}