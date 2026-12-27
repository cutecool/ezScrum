package com.ezscrum.tag.application.usecase;

import java.util.List;
import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListTagsUseCase extends Usecase<ListTagsUseCase.Input, ResultOutput<List<TagDto>>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}