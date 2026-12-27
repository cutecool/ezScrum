package com.ezscrum.report.application.usecase;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ExportStoriesCsvUseCase
        extends Usecase<ExportStoriesCsvUseCase.Input, ResultOutput<byte[]>, UsecaseException> {

    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {
    }
}