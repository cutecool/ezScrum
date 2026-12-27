package com.ezscrum.attachfile.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.attachfile.application.service.AttachFileService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListAttachFilesUseCaseImpl implements ListAttachFilesUseCase {

    private final AttachFileService attachFileService;

    public ListAttachFilesUseCaseImpl(AttachFileService attachFileService) {
        this.attachFileService = attachFileService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<AttachFileDto>> output) throws UsecaseException {
        output.setResult(attachFileService.listByIssue(input.projectId(), input.issueType(), input.issueId()));
    }
}