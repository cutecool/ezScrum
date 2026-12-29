package com.ezscrum.project.application.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListVisibleProjectsUseCaseImpl implements ListVisibleProjectsUseCase {

    private final ProjectDao projectDao;

    public ListVisibleProjectsUseCaseImpl(ProjectDao projectDao) {
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<ProjectDto>> output) throws UsecaseException {
        List<ProjectObject> all = projectDao.getAllProjects();
        if (input.isSystemAdmin()) {
            output.setResult(all.stream()
                    .sorted(Comparator.comparing(ProjectObject::getName, String.CASE_INSENSITIVE_ORDER))
                    .map(ProjectDto::from)
                    .toList());
            return;
        }
        Set<Long> allowedIds = input.allowedProjectIds() != null ? input.allowedProjectIds() : Set.of();
        output.setResult(all.stream()
                .filter(p -> allowedIds.contains(p.getId()))
                .sorted(Comparator.comparing(ProjectObject::getName, String.CASE_INSENSITIVE_ORDER))
                .map(ProjectDto::from)
                .toList());
    }
}