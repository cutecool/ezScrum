package com.ezscrum.unplanned.application.usecase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.application.support.UnplannedSupport;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public class ListUnplannedUseCaseImpl implements ListUnplannedUseCase {

    private final UnplannedDao unplannedDao;
    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public ListUnplannedUseCaseImpl(UnplannedDao unplannedDao, AccountDao accountDao, ProjectDao projectDao) {
        this.unplannedDao = unplannedDao;
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<UnplannedDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<UnplannedObject> items = (input.sprintId() != null && input.sprintId() > 0)
                    ? unplannedDao.getUnplannedBySprintId(input.sprintId()).stream()
                            .filter(u -> u.getProjectObjectId() == input.projectId())
                            .toList()
                    : unplannedDao.getUnplannedsInProject(input.projectId());
            Map<Long, AccountObject> accountCache = new HashMap<>();
            output.setResult(items.stream()
                    .map(u -> UnplannedSupport.toDto(unplannedDao, accountDao, u, accountCache))
                    .toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list unplanned items: " + e.getMessage(), e);
        }
    }
}