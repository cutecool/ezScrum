package com.ezscrum.tag.application.usecase;

import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateTagUseCase extends Usecase<UpdateTagUseCase.Input, ResultOutput<TagDto>, UsecaseException> {
    record Input(long projectId, long tagId, String name) implements com.ezscrum.shared.application.usecase.Input {}
}