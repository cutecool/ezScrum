package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public class CreateUnplannedUseCaseImpl implements CreateUnplannedUseCase {

    private final UnplannedDao unplannedDao;
    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public CreateUnplannedUseCaseImpl(UnplannedDao unplannedDao, AccountDao accountDao, ProjectDao projectDao) {
        this.unplannedDao = unplannedDao;
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        UnplannedObject obj = new UnplannedObject()
                .setProjectObjectId(input.projectId())
                .setSprintObjectId(Math.max(0L, input.sprintId()))
                .setName(input.name().trim())
                .setHandlerId(input.handlerId() != null && input.handlerId() > 0 ? input.handlerId() : 0L)
                .setEstimation(input.estimation() != null ? input.estimation() : 0)
                .setActual(input.actual() != null ? input.actual() : 0)
                .setStatus(input.status() != null ? input.status() : UnplannedStatus.NEW)
                .setNotes(input.notes() != null ? input.notes() : "");
        try {
            long id = unplannedDao.create(obj);
            if (input.partnerIds() != null) {
                for (Long pid : input.partnerIds()) {
                    if (pid != null && pid > 0) {
                        unplannedDao.addPartner(id, pid, input.projectId());
                    }
                }
            }
            output.setResult(UnplannedSupport.toDto(
                    unplannedDao, accountDao,
                    UnplannedSupport.requireUnplanned(unplannedDao, input.projectId(), id),
                    new HashMap<>()));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create unplanned item: " + e.getMessage(), e);
        }
    }
}