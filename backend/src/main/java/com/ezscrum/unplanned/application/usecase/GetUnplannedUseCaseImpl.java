package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;

public class GetUnplannedUseCaseImpl implements GetUnplannedUseCase {

    private final UnplannedDao unplannedDao;
    private final AccountDao accountDao;

    public GetUnplannedUseCaseImpl(UnplannedDao unplannedDao, AccountDao accountDao) {
        this.unplannedDao = unplannedDao;
        this.accountDao = accountDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        output.setResult(UnplannedSupport.toDto(
                unplannedDao, accountDao,
                UnplannedSupport.requireUnplanned(unplannedDao, input.projectId(), input.unplannedId()),
                new HashMap<>()));
    }
}