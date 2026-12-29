package com.ezscrum.release.application.support;

import java.util.Date;
import java.util.List;

import com.ezscrum.infrastructure.util.DateUtil;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.dto.ReleaseDto;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;

public final class ReleaseSupport {

    private ReleaseSupport() {
    }

    public static ReleaseObject requireRelease(ReleaseGateway releaseGateway, long projectId, long releaseId) {
        try {
            ReleaseObject release = releaseGateway.get(releaseId);
            if (release == null || release.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Release not found: " + releaseId);
            }
            return release;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load release: " + e.getMessage(), e);
        }
    }

    public static ReleaseDto loadReleaseDto(ReleaseGateway releaseGateway, SprintGateway sprintGateway, long projectId, long releaseId) {
        ReleaseObject release = requireRelease(releaseGateway, projectId, releaseId);
        try {
            List<SprintObject> allSprints = sprintGateway.getSprintsByProjectId(projectId);
            return toDto(release, allSprints);
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load release: " + e.getMessage(), e);
        }
    }

    public static ReleaseDto toDto(ReleaseObject r, List<SprintObject> allSprints) {
        List<Long> sprintIds = List.of();
        if (r.getStartDate() != null && r.getDueDate() != null) {
            long rStart = r.getStartDate().getTime();
            long rDue = r.getDueDate().getTime();
            sprintIds = allSprints.stream()
                    .filter(s -> s.getStartDate() != null && s.getEndDate() != null
                            && s.getStartDate().getTime() >= rStart
                            && s.getEndDate().getTime() <= rDue)
                    .map(SprintObject::getId)
                    .toList();
        }
        return new ReleaseDto(
                r.getId(),
                r.getReleaseId(),
                r.getProjectId(),
                r.getName(),
                r.getDescription(),
                r.getStartDateString(),
                r.getEndDateString(),
                sprintIds,
                r.getCreateTime(),
                r.getUpdateTime()
        );
    }

    public static String normalizeDateString(String raw) {
        return DateUtil.dateToString(SprintSupport.parseDateOrDefault(raw, new Date()));
    }
}