package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;

public class GetReleaseUseCaseImpl implements GetReleaseUseCase {

    private final ReleaseGateway releaseGateway;
    private final SprintGateway sprintGateway;

    public GetReleaseUseCaseImpl(ReleaseGateway releaseGateway, SprintGateway sprintGateway) {
        this.releaseGateway = releaseGateway;
        this.sprintGateway = sprintGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        output.setResult(ReleaseSupport.loadReleaseDto(releaseGateway, sprintGateway, input.projectId(), input.releaseId()));
    }
}