package com.ezscrum.task.application.support;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.dto.PartnerDto;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public final class TaskSupport {

    private TaskSupport() {
    }

    public static TaskObject requireTask(TaskGateway taskGateway, long projectId, long taskId) {
        try {
            TaskObject task = taskGateway.get(taskId);
            if (task == null || task.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Task not found: " + taskId);
            }
            return task;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load task: " + e.getMessage(), e);
        }
    }

    public static TaskDto toDto(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway,
                                TaskObject t, Map<Long, AccountObject> accountCache) {
        String handlerName = "";
        if (t.getHandlerId() > 0) {
            AccountObject handler = accountCache.computeIfAbsent(t.getHandlerId(), accountGateway::get);
            handlerName = handler != null ? handler.getDisplayName() : ("#" + t.getHandlerId());
        }
        List<PartnerDto> partners = new ArrayList<>();
        try {
            for (Long pid : taskGateway.getPartnersIdOfTask(t.getId())) {
                AccountObject acc = accountCache.computeIfAbsent(pid, accountGateway::get);
                if (acc != null) {
                    partners.add(new PartnerDto(acc.getId(), acc.getUsername(), acc.getDisplayName()));
                }
            }
            partners.sort(Comparator.comparing(PartnerDto::displayName, String.CASE_INSENSITIVE_ORDER));
        } catch (GatewayCheckException ignored) {
        }

        double effectiveRemains = resolveEffectiveRemains(historyGateway, t);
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

    public static void replacePartners(TaskGateway taskGateway, HistoryGateway historyGateway,
                                       long projectId, long taskId, List<Long> newPartnerIds, long actingAccountId) {
        try {
            List<Long> existing = taskGateway.getPartnersIdOfTask(taskId);
            for (Long oldPid : existing) {
                taskGateway.removePartner(taskId, oldPid);
            }
            List<String> recorded = new ArrayList<>();
            for (Long pid : newPartnerIds) {
                if (pid != null && pid > 0) {
                    taskGateway.addPartner(taskId, pid, projectId);
                    recorded.add(String.valueOf(pid));
                }
            }
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.PARTNERS,
                    String.join(",", recorded), actingAccountId);
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to update partners: " + e.getMessage(), e);
        }
    }

    private static double resolveEffectiveRemains(HistoryGateway historyGateway, TaskObject task) {
        if (task.getStatus() == TaskStatus.DONE) {
            return 0.0;
        }
        if (task.getRemains() > 0.0 || task.getEstimate() <= 0.0) {
            return task.getRemains();
        }
        try {
            List<HistoryObject> histories = historyGateway.getByIssue(task.getId(), IssueType.TASK);
            boolean hasRemainsHistory = histories.stream()
                    .anyMatch(h -> h.getHistoryType() == HistoryType.REMAINS);
            return hasRemainsHistory ? task.getRemains() : task.getEstimate();
        } catch (GatewayCheckException ex) {
            return task.getRemains();
        }
    }
}