package com.ezscrum.project.application.usecase;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface RemoveProjectMemberUseCase extends Usecase<RemoveProjectMemberUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long accountId, RoleEnum role) implements com.ezscrum.shared.application.usecase.Input {}
}