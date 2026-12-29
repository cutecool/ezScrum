package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;

public class UpdateReleaseUseCaseImpl implements UpdateReleaseUseCase {

    private final ReleaseGateway releaseGateway;
    private final SprintGateway sprintGateway;

    public UpdateReleaseUseCaseImpl(ReleaseGateway releaseGateway, SprintGateway sprintGateway) {
        this.releaseGateway = releaseGateway;
        this.sprintGateway = sprintGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        ReleaseObject existing = ReleaseSupport.requireRelease(releaseGateway, input.projectId(), input.releaseId());
        if (input.name() != null && !input.name().isBlank()) {
            existing.setName(input.name().trim());
        }
        if (input.description() != null) {
            existing.setDescription(input.description().trim());
        }
        if (input.startDate() != null && !input.startDate().isBlank()) {
            existing.setStartDate(ReleaseSupport.normalizeDateString(input.startDate()));
        }
        if (input.dueDate() != null && !input.dueDate().isBlank()) {
            existing.setDueDate(ReleaseSupport.normalizeDateString(input.dueDate()));
        }
        releaseGateway.update(existing);
        output.setResult(ReleaseSupport.loadReleaseDto(releaseGateway, sprintGateway, input.projectId(), input.releaseId()));
    }
}