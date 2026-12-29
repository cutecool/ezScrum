package com.ezscrum.pat.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.pat.adapter.out.persistence.PersonalAccessTokenGateway;
import com.ezscrum.pat.application.dto.PatDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListPatsUseCaseImpl implements ListPatsUseCase {

    private final PersonalAccessTokenGateway patGateway;

    public ListPatsUseCaseImpl(PersonalAccessTokenGateway patGateway) {
        this.patGateway = patGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<PatDto>> output) throws UsecaseException {
        output.setResult(patGateway.findByAccountId(input.accountId()).stream()
                .map(PatDto::from)
                .toList());
    }
}