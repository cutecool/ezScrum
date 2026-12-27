package com.ezscrum.release.application.usecase;

import java.util.List;
import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListReleasesUseCase extends Usecase<ListReleasesUseCase.Input, ResultOutput<List<ReleaseDto>>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}