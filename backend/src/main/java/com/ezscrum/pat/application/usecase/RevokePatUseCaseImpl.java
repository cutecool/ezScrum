package com.ezscrum.pat.application.usecase;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.pat.adapter.out.persistence.PersonalAccessTokenGateway;
import com.ezscrum.pat.domain.model.PersonalAccessToken;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public class RevokePatUseCaseImpl implements RevokePatUseCase {

    private final PersonalAccessTokenGateway patGateway;

    public RevokePatUseCaseImpl(PersonalAccessTokenGateway patGateway) {
        this.patGateway = patGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        PersonalAccessToken token = patGateway.findById(input.patId())
                .orElseThrow(() -> new ResourceNotFoundException("PAT not found: " + input.patId()));
        if (!input.isSystemAdmin() && token.getAccountId() != input.actingAccountId()) {
            throw new AccessDeniedException("Cannot revoke another user's PAT");
        }
        patGateway.revoke(input.patId());
    }
}