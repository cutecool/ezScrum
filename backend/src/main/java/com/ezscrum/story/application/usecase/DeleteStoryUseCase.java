package com.ezscrum.story.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteStoryUseCase extends Usecase<DeleteStoryUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long storyId) implements com.ezscrum.shared.application.usecase.Input {}
}