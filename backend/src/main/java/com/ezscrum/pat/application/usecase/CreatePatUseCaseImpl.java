package com.ezscrum.pat.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.pat.adapter.out.persistence.PersonalAccessTokenGateway;
import com.ezscrum.pat.application.dto.CreatedPatDto;
import com.ezscrum.pat.application.dto.PatDto;
import com.ezscrum.pat.domain.enums.PatScope;
import com.ezscrum.pat.domain.model.PersonalAccessToken;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class CreatePatUseCaseImpl implements CreatePatUseCase {

    private final PersonalAccessTokenGateway patGateway;

    public CreatePatUseCaseImpl(PersonalAccessTokenGateway patGateway) {
        this.patGateway = patGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<CreatedPatDto> output) throws UsecaseException {
        String trimmedName = input.name().trim();
        PatScope scope = input.scope() != null ? input.scope() : PatScope.READ_ONLY;
        long now = System.currentTimeMillis();
        Long expiresAt = (input.expiresInDays() != null && input.expiresInDays() > 0)
                ? now + input.expiresInDays() * 86_400_000L
                : null;

        String rawToken = patGateway.generateRawToken();
        String prefix = rawToken.substring(0, Math.min(rawToken.length(), 16));
        String hash = PersonalAccessTokenGateway.sha256Hex(rawToken);

        PersonalAccessToken saved = patGateway.create(new PersonalAccessToken()
                .setAccountId(input.accountId())
                .setName(trimmedName)
                .setTokenPrefix(prefix)
                .setTokenHash(hash)
                .setScope(scope)
                .setExpiresAt(expiresAt)
                .setRevoked(false)
                .setCreateTime(now));

        output.setResult(new CreatedPatDto(PatDto.from(saved), rawToken));
    }
}