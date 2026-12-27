package com.ezscrum.release.application.service;

import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.story.application.service.StoryService;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.infrastructure.util.DateUtil;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class ReleaseService {

    private final ReleaseDao releaseDao;
    private final SprintDao sprintDao;
    private final ProjectService projectService;
    private final StoryService storyService;

    public ReleaseService(ReleaseDao releaseDao,
                          SprintDao sprintDao,
                          ProjectService projectService,
                          StoryService storyService) {
        this.releaseDao = releaseDao;
        this.sprintDao = sprintDao;
        this.projectService = projectService;
        this.storyService = storyService;
    }

    public record ReleaseDto(
            long id,
            long releaseId,
            long projectId,
            String name,
            String description,
            String startDate,
            String dueDate,
            List<Long> sprintIds,
            long createTime,
            long updateTime
    ) {
    }

    @Transactional(readOnly = true)
    public List<ReleaseDto> listReleases(long projectId) {
        projectService.requireProject(projectId);
        try {
            List<SprintObject> allSprints = sprintDao.getSprintsByProjectId(projectId);
            return releaseDao.getReleasesByProjectId(projectId).stream()
                    .sorted(Comparator.comparingLong(ReleaseObject::getReleaseId).reversed())
                    .map(r -> toDto(r, allSprints))
                    .toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list releases: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public ReleaseDto getRelease(long projectId, long releaseId) {
        ReleaseObject release = requireRelease(projectId, releaseId);
        try {
            List<SprintObject> allSprints = sprintDao.getSprintsByProjectId(projectId);
            return toDto(release, allSprints);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load release: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<StoryService.StoryDto> listReleaseStories(long projectId, long releaseId) {
        ReleaseDto release = getRelease(projectId, releaseId);
        java.util.Set<Long> sprintIdSet = java.util.Set.copyOf(release.sprintIds());
        if (sprintIdSet.isEmpty()) {
            return List.of();
        }
        return storyService.listStories(projectId, null, false).stream()
                .filter(s -> s.sprintId() != null && sprintIdSet.contains(s.sprintId()))
                .toList();
    }

    @Transactional
    public ReleaseDto createRelease(long projectId, String name, String description,
                                    String startDate, String dueDate) {
        projectService.requireProject(projectId);
        String normalizedStart = normalizeDateString(startDate);
        String normalizedDue = normalizeDateString(dueDate);
        ReleaseObject release = new ReleaseObject()
                .setProjectId(projectId)
                .setName(name.trim())
                .setDescription(description != null ? description.trim() : "")
                .setStartDate(normalizedStart)
                .setDueDate(normalizedDue);
        try {
            long id = releaseDao.create(release);
            return getRelease(projectId, id);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create release: " + e.getMessage(), e);
        }
    }

    @Transactional
    public ReleaseDto updateRelease(long projectId, long releaseId, String name, String description,
                                    String startDate, String dueDate) {
        ReleaseObject existing = requireRelease(projectId, releaseId);
        if (name != null && !name.isBlank()) {
            existing.setName(name.trim());
        }
        if (description != null) {
            existing.setDescription(description.trim());
        }
        if (startDate != null && !startDate.isBlank()) {
            existing.setStartDate(normalizeDateString(startDate));
        }
        if (dueDate != null && !dueDate.isBlank()) {
            existing.setDueDate(normalizeDateString(dueDate));
        }
        releaseDao.update(existing);
        return getRelease(projectId, releaseId);
    }

    @Transactional
    public void deleteRelease(long projectId, long releaseId) {
        requireRelease(projectId, releaseId);
        releaseDao.delete(releaseId);
    }

    public ReleaseObject requireRelease(long projectId, long releaseId) {
        try {
            ReleaseObject release = releaseDao.get(releaseId);
            if (release == null || release.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Release not found: " + releaseId);
            }
            return release;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load release: " + e.getMessage(), e);
        }
    }

    private ReleaseDto toDto(ReleaseObject r, List<SprintObject> allSprints) {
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

    private static String normalizeDateString(String raw) {
        return DateUtil.dateToString(SprintService.parseDateOrDefault(raw, new java.util.Date()));
    }
}
