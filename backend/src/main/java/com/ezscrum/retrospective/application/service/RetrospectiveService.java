package com.ezscrum.retrospective.application.service;

import com.ezscrum.project.application.service.ProjectService;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveDao;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class RetrospectiveService {

    private final RetrospectiveDao retrospectiveDao;
    private final ProjectService projectService;

    public RetrospectiveService(RetrospectiveDao retrospectiveDao, ProjectService projectService) {
        this.retrospectiveDao = retrospectiveDao;
        this.projectService = projectService;
    }

    public record RetrospectiveDto(
            long id,
            long retrospectiveId,
            long projectId,
            long sprintId,
            String name,
            String description,
            String type,
            String status,
            long createTime,
            long updateTime
    ) {
        public static RetrospectiveDto from(RetrospectiveObject r) {
            return new RetrospectiveDto(
                    r.getId(),
                    r.getRetrospectiveId(),
                    r.getProjectId(),
                    r.getSprintId(),
                    r.getName(),
                    r.getDescription(),
                    r.getType(),
                    r.getStatus(),
                    r.getCreateTime(),
                    r.getUpdateTime()
            );
        }
    }

    @Transactional(readOnly = true)
    public List<RetrospectiveDto> listRetrospectives(long projectId, Long sprintId) {
        projectService.requireProject(projectId);
        try {
            List<RetrospectiveObject> list = (sprintId != null && sprintId > 0)
                    ? retrospectiveDao.getRetrospectivesBySprintId(sprintId).stream()
                            .filter(r -> r.getProjectId() == projectId)
                            .toList()
                    : retrospectiveDao.getRetrospectivesByProjectId(projectId);
            return list.stream().map(RetrospectiveDto::from).toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list retrospectives: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public RetrospectiveDto getRetrospective(long projectId, long retroId) {
        return RetrospectiveDto.from(requireRetrospective(projectId, retroId));
    }

    @Transactional
    public RetrospectiveDto createRetrospective(long projectId, long sprintId, String name,
                                                String description, String type, String status) {
        projectService.requireProject(projectId);
        RetrospectiveObject obj = new RetrospectiveObject()
                .setProjectId(projectId)
                .setSprintId(Math.max(0L, sprintId))
                .setName(name.trim())
                .setDescription(description != null ? description : "")
                .setType(type != null && !type.isBlank() ? type.trim() : "Good")
                .setStatus(status != null && !status.isBlank() ? status.trim() : "new");
        try {
            long id = retrospectiveDao.create(obj);
            return getRetrospective(projectId, id);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create retrospective: " + e.getMessage(), e);
        }
    }

    @Transactional
    public RetrospectiveDto updateRetrospective(long projectId, long retroId, Long sprintId, String name,
                                                String description, String type, String status) {
        RetrospectiveObject existing = requireRetrospective(projectId, retroId);
        if (sprintId != null) {
            existing.setSprintId(Math.max(0L, sprintId));
        }
        if (name != null && !name.isBlank()) {
            existing.setName(name.trim());
        }
        if (description != null) {
            existing.setDescription(description);
        }
        if (type != null && !type.isBlank()) {
            existing.setType(type.trim());
        }
        if (status != null && !status.isBlank()) {
            existing.setStatus(status.trim());
        }
        retrospectiveDao.update(existing);
        return getRetrospective(projectId, retroId);
    }

    @Transactional
    public void deleteRetrospective(long projectId, long retroId) {
        requireRetrospective(projectId, retroId);
        retrospectiveDao.delete(retroId);
    }

    private RetrospectiveObject requireRetrospective(long projectId, long retroId) {
        try {
            RetrospectiveObject obj = retrospectiveDao.get(retroId);
            if (obj == null || obj.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Retrospective not found: " + retroId);
            }
            return obj;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load retrospective: " + e.getMessage(), e);
        }
    }
}
