package com.ezscrum.release.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;
import com.ezscrum.release.application.service.ReleaseService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListReleasesUseCaseImpl implements ListReleasesUseCase {

    private final ReleaseService releaseService;

    public ListReleasesUseCaseImpl(ReleaseService releaseService) {
        this.releaseService = releaseService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<ReleaseDto>> output) throws UsecaseException {
        output.setResult(releaseService.listReleases(input.projectId()));
    }
}