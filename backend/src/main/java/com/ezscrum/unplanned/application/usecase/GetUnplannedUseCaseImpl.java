package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;

public class GetUnplannedUseCaseImpl implements GetUnplannedUseCase {

    private final UnplannedGateway unplannedGateway;
    private final AccountGateway accountGateway;

    public GetUnplannedUseCaseImpl(UnplannedGateway unplannedGateway, AccountGateway accountGateway) {
        this.unplannedGateway = unplannedGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        output.setResult(UnplannedSupport.toDto(
                unplannedGateway, accountGateway,
                UnplannedSupport.requireUnplanned(unplannedGateway, input.projectId(), input.unplannedId()),
                new HashMap<>()));
    }
}