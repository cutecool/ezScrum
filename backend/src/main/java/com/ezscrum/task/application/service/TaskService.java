package com.ezscrum.task.application.service;

import com.ezscrum.history.application.service.HistoryService;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.story.application.service.StoryService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.task.domain.model.TaskObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class TaskService {

    private final TaskDao taskDao;
    private final AccountDao accountDao;
    private final HistoryDao historyDao;
    private final ProjectService projectService;
    private final StoryService storyService;
    private final HistoryService historyService;

    public TaskService(TaskDao taskDao,
                       AccountDao accountDao,
                       HistoryDao historyDao,
                       ProjectService projectService,
                       StoryService storyService,
                       HistoryService historyService) {
        this.taskDao = taskDao;
        this.accountDao = accountDao;
        this.historyDao = historyDao;
        this.projectService = projectService;
        this.storyService = storyService;
        this.historyService = historyService;
    }

    public record PartnerDto(long accountId, String username, String displayName) {
    }

    public record TaskDto(
            long id,
            long taskId,
            long projectId,
            Long storyId,
            String name,
            TaskStatus status,
            String statusLabel,
            long handlerId,
            String handlerName,
            List<PartnerDto> partners,
            double estimate,
            double remains,
            double actual,
            String notes,
            long createTime,
            long updateTime
    ) {
    }

    @Transactional(readOnly = true)
    public List<TaskDto> listTasks(long projectId, Long storyId, Boolean unassignedOnly) {
        projectService.requireProject(projectId);
        try {
            List<TaskObject> tasks;
            if (Boolean.TRUE.equals(unassignedOnly)) {
                tasks = taskDao.getTasksWithoutStory(projectId);
            } else if (storyId != null && storyId > 0) {
                storyService.requireStory(projectId, storyId);
                tasks = taskDao.getTasksByStoryId(storyId);
            } else {
                tasks = taskDao.getTasksWithoutStory(projectId);
            }
            Map<Long, AccountObject> accountCache = new HashMap<>();
            return tasks.stream()
                    .map(t -> toDto(t, accountCache))
                    .toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list tasks: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public TaskDto getTask(long projectId, long taskId) {
        TaskObject task = requireTask(projectId, taskId);
        return toDto(task, new HashMap<>());
    }

    @Transactional
    public TaskDto createTask(long projectId, Long storyId, String name, Double estimate,
                              String notes, Long handlerId, List<Long> partnerIds, long actingAccountId) {
        projectService.requireProject(projectId);
        if (storyId != null && storyId > 0) {
            storyService.requireStory(projectId, storyId);
        }
        double est = estimate != null ? estimate : 0.0;
        TaskObject task = new TaskObject(projectId)
                .setName(name.trim())
                .setEstimate(est)
                .setRemains(est)
                .setActual(0.0)
                .setNotes(notes != null ? notes : "")
                .setHandlerId(handlerId != null && handlerId > 0 ? handlerId : 0L)
                .setStatus(TaskStatus.UNCHECK)
                .setStoryId(storyId != null && storyId > 0 ? storyId : null);
        try {
            long id = taskDao.create(task);
            TaskObject created = requireTask(projectId, id);
            historyService.record(projectId, id, IssueType.TASK, HistoryType.CREATE_TASK,
                    String.valueOf(created.getTaskId()), actingAccountId);
            if (created.getStoryId() != null && created.getStoryId() > 0) {
                historyService.record(projectId, id, IssueType.TASK, HistoryType.APPEND_TO_STORY,
                        String.valueOf(created.getStoryId()), actingAccountId);
            }
            if (est > 0) {
                historyService.record(projectId, id, IssueType.TASK, HistoryType.ESTIMATION,
                        HistoryService.formatNumber(String.valueOf(est)), actingAccountId);
                historyService.record(projectId, id, IssueType.TASK, HistoryType.REMAINS,
                        HistoryService.formatNumber(String.valueOf(est)), actingAccountId);
            }
            if (partnerIds != null) {
                for (Long pid : partnerIds) {
                    if (pid != null && pid > 0) {
                        taskDao.addPartner(id, pid, projectId);
                    }
                }
            }
            return getTask(projectId, id);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create task: " + e.getMessage(), e);
        }
    }

    @Transactional
    public TaskDto updateTask(long projectId, long taskId, String name, Long handlerId,
                              Double estimate, Double remains, Double actual,
                              TaskStatus status, String notes, Long storyId, boolean updateStory,
                              List<Long> partnerIds, long actingAccountId) {
        TaskObject existing = requireTask(projectId, taskId);
        if (name != null && !Objects.equals(existing.getName(), name.trim())) {
            existing.setName(name.trim());
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.NAME, existing.getName(), actingAccountId);
        }
        if (handlerId != null && existing.getHandlerId() != handlerId) {
            existing.setHandlerId(Math.max(0L, handlerId));
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.HANDLER,
                    String.valueOf(existing.getHandlerId()), actingAccountId);
        }
        if (estimate != null && Double.compare(existing.getEstimate(), estimate) != 0) {
            existing.setEstimate(estimate);
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.ESTIMATION,
                    HistoryService.formatNumber(String.valueOf(estimate)), actingAccountId);
        }
        if (remains != null && Double.compare(existing.getRemains(), remains) != 0) {
            existing.setRemains(remains);
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.REMAINS,
                    HistoryService.formatNumber(String.valueOf(remains)), actingAccountId);
        }
        if (actual != null && Double.compare(existing.getActual(), actual) != 0) {
            existing.setActual(actual);
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.ACTUAL,
                    HistoryService.formatNumber(String.valueOf(actual)), actingAccountId);
        }
        if (status != null && existing.getStatus() != status) {
            existing.setStatus(status);
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.STATUS,
                    status.getName(), actingAccountId);
        }
        if (notes != null && !Objects.equals(existing.getNotes(), notes)) {
            existing.setNotes(notes);
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.NOTE, notes, actingAccountId);
        }
        if (updateStory) {
            Long normalized = (storyId != null && storyId > 0) ? storyId : null;
            if (normalized != null) {
                storyService.requireStory(projectId, normalized);
            }
            if (!Objects.equals(existing.getStoryId(), normalized)) {
                Long prev = existing.getStoryId();
                existing.setStoryId(normalized);
                if (prev != null && prev > 0) {
                    historyService.record(projectId, taskId, IssueType.TASK, HistoryType.REMOVE_FROM_STORY,
                            String.valueOf(prev), actingAccountId);
                }
                if (normalized != null) {
                    historyService.record(projectId, taskId, IssueType.TASK, HistoryType.APPEND_TO_STORY,
                            String.valueOf(normalized), actingAccountId);
                }
            }
        }
        taskDao.update(existing);
        if (partnerIds != null) {
            replacePartners(projectId, taskId, partnerIds, actingAccountId);
        }
        return getTask(projectId, taskId);
    }

    @Transactional
    public TaskDto checkOutTask(long projectId, long taskId, long handlerId,
                                List<Long> partnerIds, String notes, long actingAccountId) {
        return updateTask(projectId, taskId, null, handlerId, null, null, null,
                TaskStatus.CHECKOUT, notes, null, false, partnerIds, actingAccountId);
    }

    @Transactional
    public TaskDto doneTask(long projectId, long taskId, Double actual, String notes, long actingAccountId) {
        return updateTask(projectId, taskId, null, null, null, 0.0, actual,
                TaskStatus.DONE, notes, null, false, null, actingAccountId);
    }

    @Transactional
    public TaskDto reopenTask(long projectId, long taskId, Double remains, String notes, long actingAccountId) {
        return updateTask(projectId, taskId, null, null, null, remains, null,
                TaskStatus.CHECKOUT, notes, null, false, null, actingAccountId);
    }

    @Transactional
    public TaskDto resetTask(long projectId, long taskId, String notes, long actingAccountId) {
        return updateTask(projectId, taskId, null, 0L, null, null, null,
                TaskStatus.UNCHECK, notes, null, false, List.of(), actingAccountId);
    }

    @Transactional
    public void deleteTask(long projectId, long taskId) {
        requireTask(projectId, taskId);
        historyService.deleteByIssue(taskId, IssueType.TASK);
        taskDao.delete(taskId);
    }

    public TaskObject requireTask(long projectId, long taskId) {
        try {
            TaskObject task = taskDao.get(taskId);
            if (task == null || task.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Task not found: " + taskId);
            }
            return task;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load task: " + e.getMessage(), e);
        }
    }

    public TaskDto toDto(TaskObject t, Map<Long, AccountObject> accountCache) {
        String handlerName = "";
        if (t.getHandlerId() > 0) {
            AccountObject handler = accountCache.computeIfAbsent(t.getHandlerId(), accountDao::get);
            handlerName = handler != null ? handler.getDisplayName() : ("#" + t.getHandlerId());
        }
        List<PartnerDto> partners = new ArrayList<>();
        try {
            for (Long pid : taskDao.getPartnersIdOfTask(t.getId())) {
                AccountObject acc = accountCache.computeIfAbsent(pid, accountDao::get);
                if (acc != null) {
                    partners.add(new PartnerDto(acc.getId(), acc.getUsername(), acc.getDisplayName()));
                }
            }
            partners.sort(Comparator.comparing(PartnerDto::displayName, String.CASE_INSENSITIVE_ORDER));
        } catch (DaoCheckException ignored) {
        }

        double effectiveRemains = resolveEffectiveRemains(t);
        TaskStatus status = t.getStatus() != null ? t.getStatus() : TaskStatus.UNCHECK;
        return new TaskDto(
                t.getId(),
                t.getTaskId(),
                t.getProjectId(),
                t.getStoryId(),
                t.getName(),
                status,
                status.getName(),
                t.getHandlerId(),
                handlerName,
                partners,
                t.getEstimate(),
                effectiveRemains,
                t.getActual(),
                t.getNotes(),
                t.getCreateTime(),
                t.getUpdateTime()
        );
    }

    private double resolveEffectiveRemains(TaskObject task) {
        if (task.getStatus() == TaskStatus.DONE) {
            return 0.0;
        }
        if (task.getRemains() > 0.0 || task.getEstimate() <= 0.0) {
            return task.getRemains();
        }
        try {
            List<HistoryObject> histories = historyDao.getByIssue(task.getId(), IssueType.TASK);
            boolean hasRemainsHistory = histories.stream()
                    .anyMatch(h -> h.getHistoryType() == HistoryType.REMAINS);
            return hasRemainsHistory ? task.getRemains() : task.getEstimate();
        } catch (DaoCheckException ex) {
            return task.getRemains();
        }
    }

    private void replacePartners(long projectId, long taskId, List<Long> newPartnerIds, long actingAccountId) {
        try {
            List<Long> existing = taskDao.getPartnersIdOfTask(taskId);
            for (Long oldPid : existing) {
                taskDao.removePartner(taskId, oldPid);
            }
            List<String> recorded = new ArrayList<>();
            for (Long pid : newPartnerIds) {
                if (pid != null && pid > 0) {
                    taskDao.addPartner(taskId, pid, projectId);
                    recorded.add(String.valueOf(pid));
                }
            }
            historyService.record(projectId, taskId, IssueType.TASK, HistoryType.PARTNERS,
                    String.join(",", recorded), actingAccountId);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to update partners: " + e.getMessage(), e);
        }
    }
}
