package com.ezscrum.tag.application.usecase;

import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CreateTagUseCase extends Usecase<CreateTagUseCase.Input, ResultOutput<TagDto>, UsecaseException> {
    record Input(long projectId, String name) implements com.ezscrum.shared.application.usecase.Input {}
}