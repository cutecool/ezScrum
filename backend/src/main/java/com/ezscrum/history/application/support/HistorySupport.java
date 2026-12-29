package com.ezscrum.history.application.support;

import java.util.Map;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.dto.HistoryDto;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.shared.domain.enums.IssueType;

public final class HistorySupport {

    private HistorySupport() {
    }

    public static void record(HistoryGateway historyGateway, long projectId, long issueObjectId, IssueType issueType,
                              HistoryType historyType, String newValue, long accountId) {
        HistoryObject history = new HistoryObject()
                .setProjectObjectId(projectId)
                .setIssueObjectId(issueObjectId)
                .setIssueType(issueType)
                .setHistoryType(historyType)
                .setNewValue(newValue != null ? newValue : "")
                .setAccountObjectId(accountId)
                .setCreateTime(System.currentTimeMillis());
        historyGateway.create(history);
    }

    public static HistoryDto toDto(AccountGateway accountGateway, HistoryObject h, Map<Long, String> accountNameCache) {
        HistoryType type = h.getHistoryType();
        String value = h.getNewValue() != null ? h.getNewValue().trim() : "";
        String description = formatDescription(accountGateway, type, value, accountNameCache);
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

    private static String formatDescription(AccountGateway accountGateway, HistoryType type, String value, Map<Long, String> accountNameCache) {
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
            case HANDLER -> "Change Handler to " + resolveAccountDisplayName(accountGateway, value, accountNameCache);
            case STATUS -> "Change [Status] to " + formatStatusValue(value);
            case NAME -> "Change [Name] to \"" + value + "\"";
            case NOTE -> "Change [Note] to \"" + value + "\"";
            case HOWTODEMO -> "Change [How To Demo] to \"" + value + "\"";
            case ESTIMATION -> "Change [Estimation] to " + formatNumber(value);
            case REMAINS -> "Change [Remains] to " + formatNumber(value);
            case ACTUAL -> "Change [Actual Hour] to " + formatNumber(value);
            case IMPORTANCE -> "Change [Importance] to " + value;
            case VALUE -> "Change [Value] to " + value;
            case PARTNERS -> "Change [Partners] to " + formatPartners(accountGateway, value, accountNameCache);
            case RELEASE -> "Change [Release] to " + value;
            case RESOLUTION -> "Change [Resolution] to " + value;
            case SPECIFIC_TIME -> value.isEmpty() ? "" : "Specific Time: " + value;
            case UNKNOWN -> "";
        };
    }

    private static String resolveAccountDisplayName(AccountGateway accountGateway, String rawValue, Map<Long, String> cache) {
        if (rawValue == null || rawValue.isBlank() || "-1".equals(rawValue) || "0".equals(rawValue)) {
            return "Unassigned";
        }
        try {
            long id = Long.parseLong(rawValue);
            return cache.computeIfAbsent(id, accId -> {
                AccountObject acc = accountGateway.get(accId);
                return acc != null ? acc.getDisplayName() : ("#" + accId);
            });
        } catch (NumberFormatException ignored) {
            return rawValue;
        }
    }

    private static String formatPartners(AccountGateway accountGateway, String rawValue, Map<Long, String> cache) {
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
            sb.append(resolveAccountDisplayName(accountGateway, trimmed, cache));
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