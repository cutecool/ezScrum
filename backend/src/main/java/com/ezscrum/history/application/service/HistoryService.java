package com.ezscrum.history.application.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.domain.model.HistoryObject;

@Service
public class HistoryService {

    private final HistoryDao historyDao;
    private final AccountDao accountDao;

    public HistoryService(HistoryDao historyDao, AccountDao accountDao) {
        this.historyDao = historyDao;
        this.accountDao = accountDao;
    }

    public record HistoryDto(
            long id,
            long issueId,
            IssueType issueType,
            HistoryType historyType,
            String historyTypeLabel,
            String description,
            String rawValue,
            long accountId,
            long createTime
    ) {
    }

    @Transactional
    public void record(long projectId, long issueObjectId, IssueType issueType,
                       HistoryType historyType, String newValue, long accountId) {
        HistoryObject history = new HistoryObject()
                .setProjectObjectId(projectId)
                .setIssueObjectId(issueObjectId)
                .setIssueType(issueType)
                .setHistoryType(historyType)
                .setNewValue(newValue != null ? newValue : "")
                .setAccountObjectId(accountId)
                .setCreateTime(System.currentTimeMillis());
        historyDao.create(history);
    }

    @Transactional(readOnly = true)
    public List<HistoryDto> getHistories(long issueObjectId, IssueType issueType) {
        try {
            List<HistoryObject> raw = historyDao.getByIssue(issueObjectId, issueType);
            Map<Long, String> accountNameCache = new HashMap<>();
            return raw.stream()
                    .filter(h -> h.getHistoryType() != null && h.getHistoryType() != HistoryType.UNKNOWN)
                    .map(h -> toDto(h, accountNameCache))
                    .filter(dto -> dto.description() != null && !dto.description().isBlank())
                    .toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load histories: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void deleteByIssue(long issueObjectId, IssueType issueType) {
        historyDao.deleteByIssue(issueObjectId, issueType);
    }

    private HistoryDto toDto(HistoryObject h, Map<Long, String> accountNameCache) {
        HistoryType type = h.getHistoryType();
        String value = h.getNewValue() != null ? h.getNewValue().trim() : "";
        String description = formatDescription(type, value, accountNameCache);
        return new HistoryDto(
                h.getObjectId(),
                h.getIssueObjectId(),
                h.getIssueType(),
                type,
                type.getDescription(),
                description,
                h.getNewValue(),
                h.getAccountObjectId(),
                h.getCreateTime()
        );
    }

    private String formatDescription(HistoryType type, String value, Map<Long, String> accountNameCache) {
        return switch (type) {
            case CREATE_STORY -> "Create Story #" + value;
            case CREATE_TASK -> "Create Task #" + value;
            case CREATE_UNPLANNED -> "Create Unplanned #" + value;
            case CREATE_RETROSPECTIVE -> "Create Retrospective #" + value;
            case APPEND_TO_STORY -> "Append to Story #" + value;
            case APPEND_TO_SPRINT -> "Append to Sprint #" + value;
            case REMOVE_FROM_STORY -> "Remove from Story #" + value;
            case REMOVE_FROM_SPRINT -> "Remove from Sprint #" + value;
            case ADD_TASK -> "Add Task #" + value;
            case DROP_TASK -> "Drop Task #" + value;
            case SPRINTID -> "Change Sprint to #" + value;
            case ATTACH_FILE -> value.isEmpty() ? "" : "Add Attach File: " + value;
            case HANDLER -> "Change Handler to " + resolveAccountDisplayName(value, accountNameCache);
            case STATUS -> "Change [Status] to " + formatStatusValue(value);
            case NAME -> "Change [Name] to \"" + value + "\"";
            case NOTE -> "Change [Note] to \"" + value + "\"";
            case HOWTODEMO -> "Change [How To Demo] to \"" + value + "\"";
            case ESTIMATION -> "Change [Estimation] to " + formatNumber(value);
            case REMAINS -> "Change [Remains] to " + formatNumber(value);
            case ACTUAL -> "Change [Actual Hour] to " + formatNumber(value);
            case IMPORTANCE -> "Change [Importance] to " + value;
            case VALUE -> "Change [Value] to " + value;
            case PARTNERS -> "Change [Partners] to " + formatPartners(value, accountNameCache);
            case RELEASE -> "Change [Release] to " + value;
            case RESOLUTION -> "Change [Resolution] to " + value;
            case SPECIFIC_TIME -> value.isEmpty() ? "" : "Specific Time: " + value;
            case UNKNOWN -> "";
        };
    }

    private String resolveAccountDisplayName(String rawValue, Map<Long, String> cache) {
        if (rawValue == null || rawValue.isBlank() || "-1".equals(rawValue) || "0".equals(rawValue)) {
            return "Unassigned";
        }
        try {
            long id = Long.parseLong(rawValue);
            return cache.computeIfAbsent(id, accId -> {
                AccountObject acc = accountDao.get(accId);
                return acc != null ? acc.getDisplayName() : ("#" + accId);
            });
        } catch (NumberFormatException ignored) {
            return rawValue;
        }
    }

    private String formatPartners(String rawValue, Map<Long, String> cache) {
        if (rawValue == null || rawValue.isBlank()) {
            return "(None)";
        }
        String[] parts = rawValue.split("[,;]");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(resolveAccountDisplayName(trimmed, cache));
        }
        return sb.isEmpty() ? "(None)" : sb.toString();
    }

    public static String formatStatusValue(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return "new";
        }
        return switch (rawStatus.trim().toLowerCase()) {
            case "0", "10", "new", "not checked out" -> "new";
            case "1", "50", "assigned", "checked out" -> "assigned";
            case "80", "resolved" -> "resolved";
            case "2", "90", "closed", "done" -> "closed";
            default -> rawStatus.trim();
        };
    }

    public static String formatNumber(String raw) {
        if (raw == null || raw.isBlank()) {
            return "0";
        }
        try {
            double val = Double.parseDouble(raw);
            if (val == Math.rint(val)) {
                return String.valueOf((long) val);
            }
            return raw;
        } catch (NumberFormatException ex) {
            return raw;
        }
    }
}
