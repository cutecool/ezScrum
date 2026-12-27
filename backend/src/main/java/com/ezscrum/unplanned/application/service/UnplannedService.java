package com.ezscrum.unplanned.application.service;

import com.ezscrum.project.application.service.ProjectService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.unplanned.domain.model.UnplannedObject;
import com.ezscrum.task.application.service.TaskService.PartnerDto;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class UnplannedService {

    private final UnplannedDao unplannedDao;
    private final AccountDao accountDao;
    private final ProjectService projectService;

    public UnplannedService(UnplannedDao unplannedDao, AccountDao accountDao, ProjectService projectService) {
        this.unplannedDao = unplannedDao;
        this.accountDao = accountDao;
        this.projectService = projectService;
    }

    public record UnplannedDto(
            long id,
            long unplannedId,
            long projectId,
            long sprintId,
            String name,
            UnplannedStatus status,
            String statusLabel,
            long handlerId,
            String handlerName,
            List<PartnerDto> partners,
            int estimation,
            int actual,
            String notes,
            long createTime,
            long updateTime
    ) {
    }

    @Transactional(readOnly = true)
    public List<UnplannedDto> listUnplanned(long projectId, Long sprintId) {
        projectService.requireProject(projectId);
        try {
            List<UnplannedObject> items = (sprintId != null && sprintId > 0)
                    ? unplannedDao.getUnplannedBySprintId(sprintId).stream()
                            .filter(u -> u.getProjectObjectId() == projectId)
                            .toList()
                    : unplannedDao.getUnplannedsInProject(projectId);
            Map<Long, AccountObject> accountCache = new HashMap<>();
            return items.stream().map(u -> toDto(u, accountCache)).toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list unplanned items: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public UnplannedDto getUnplanned(long projectId, long unplannedId) {
        return toDto(requireUnplanned(projectId, unplannedId), new HashMap<>());
    }

    @Transactional
    public UnplannedDto createUnplanned(long projectId, long sprintId, String name, Long handlerId,
                                        Integer estimation, Integer actual, UnplannedStatus status,
                                        String notes, List<Long> partnerIds) {
        projectService.requireProject(projectId);
        UnplannedObject obj = new UnplannedObject()
                .setProjectObjectId(projectId)
                .setSprintObjectId(Math.max(0L, sprintId))
                .setName(name.trim())
                .setHandlerId(handlerId != null && handlerId > 0 ? handlerId : 0L)
                .setEstimation(estimation != null ? estimation : 0)
                .setActual(actual != null ? actual : 0)
                .setStatus(status != null ? status : UnplannedStatus.NEW)
                .setNotes(notes != null ? notes : "");
        try {
            long id = unplannedDao.create(obj);
            if (partnerIds != null) {
                for (Long pid : partnerIds) {
                    if (pid != null && pid > 0) {
                        unplannedDao.addPartner(id, pid, projectId);
                    }
                }
            }
            return getUnplanned(projectId, id);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create unplanned item: " + e.getMessage(), e);
        }
    }

    @Transactional
    public UnplannedDto updateUnplanned(long projectId, long unplannedId, Long sprintId, String name,
                                        Long handlerId, Integer estimation, Integer actual,
                                        UnplannedStatus status, String notes, List<Long> partnerIds) {
        UnplannedObject existing = requireUnplanned(projectId, unplannedId);
        if (sprintId != null) {
            existing.setSprintObjectId(Math.max(0L, sprintId));
        }
        if (name != null && !name.isBlank()) {
            existing.setName(name.trim());
        }
        if (handlerId != null) {
            existing.setHandlerId(Math.max(0L, handlerId));
        }
        if (estimation != null) {
            existing.setEstimation(estimation);
        }
        if (actual != null) {
            existing.setActual(actual);
        }
        if (status != null) {
            existing.setStatus(status);
        }
        if (notes != null) {
            existing.setNotes(notes);
        }
        unplannedDao.update(existing);
        if (partnerIds != null) {
            try {
                for (Long oldPid : unplannedDao.getPartnersIdOfUnplanned(unplannedId)) {
                    unplannedDao.removePartner(unplannedId, oldPid);
                }
                for (Long pid : partnerIds) {
                    if (pid != null && pid > 0) {
                        unplannedDao.addPartner(unplannedId, pid, projectId);
                    }
                }
            } catch (DaoCheckException e) {
                throw new IllegalStateException("Failed to update unplanned partners: " + e.getMessage(), e);
            }
        }
        return getUnplanned(projectId, unplannedId);
    }

    @Transactional
    public void deleteUnplanned(long projectId, long unplannedId) {
        requireUnplanned(projectId, unplannedId);
        unplannedDao.delete(unplannedId);
    }

    private UnplannedObject requireUnplanned(long projectId, long unplannedId) {
        try {
            UnplannedObject obj = unplannedDao.get(unplannedId);
            if (obj == null || obj.getProjectObjectId() != projectId) {
                throw new ResourceNotFoundException("Unplanned item not found: " + unplannedId);
            }
            return obj;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load unplanned item: " + e.getMessage(), e);
        }
    }

    private UnplannedDto toDto(UnplannedObject u, Map<Long, AccountObject> accountCache) {
        String handlerName = "";
        if (u.getHandlerId() > 0) {
            AccountObject handler = accountCache.computeIfAbsent(u.getHandlerId(), accountDao::get);
            handlerName = handler != null ? handler.getDisplayName() : ("#" + u.getHandlerId());
        }
        List<PartnerDto> partners = new ArrayList<>();
        try {
            for (Long pid : unplannedDao.getPartnersIdOfUnplanned(u.getObjectId())) {
                AccountObject acc = accountCache.computeIfAbsent(pid, accountDao::get);
                if (acc != null) {
                    partners.add(new PartnerDto(acc.getId(), acc.getUsername(), acc.getDisplayName()));
                }
            }
            partners.sort(Comparator.comparing(PartnerDto::displayName, String.CASE_INSENSITIVE_ORDER));
        } catch (DaoCheckException ignored) {
        }
        UnplannedStatus status = u.getStatus() != null ? u.getStatus() : UnplannedStatus.NEW;
        return new UnplannedDto(
                u.getObjectId(),
                u.getViewId(),
                u.getProjectObjectId(),
                u.getSprintObjectId(),
                u.getName(),
                status,
                status.getName(),
                u.getHandlerId(),
                handlerName,
                partners,
                u.getEstimation(),
                u.getActual(),
                u.getNotes(),
                u.getCreateTime(),
                u.getUpdateTime()
        );
    }
}
