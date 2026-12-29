package com.ezscrum.unplanned.application.support;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.task.application.dto.PartnerDto;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.application.dto.UnplannedDto;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public final class UnplannedSupport {

    private UnplannedSupport() {
    }

    public static UnplannedObject requireUnplanned(UnplannedGateway unplannedGateway, long projectId, long unplannedId) {
        try {
            UnplannedObject obj = unplannedGateway.get(unplannedId);
            if (obj == null || obj.getProjectObjectId() != projectId) {
                throw new ResourceNotFoundException("Unplanned item not found: " + unplannedId);
            }
            return obj;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load unplanned item: " + e.getMessage(), e);
        }
    }

    public static UnplannedDto toDto(UnplannedGateway unplannedGateway, AccountGateway accountGateway,
                                     UnplannedObject u, Map<Long, AccountObject> accountCache) {
        String handlerName = "";
        if (u.getHandlerId() > 0) {
            AccountObject handler = accountCache.computeIfAbsent(u.getHandlerId(), accountGateway::get);
            handlerName = handler != null ? handler.getDisplayName() : ("#" + u.getHandlerId());
        }
        List<PartnerDto> partners = new ArrayList<>();
        try {
            for (Long pid : unplannedGateway.getPartnersIdOfUnplanned(u.getObjectId())) {
                AccountObject acc = accountCache.computeIfAbsent(pid, accountGateway::get);
                if (acc != null) {
                    partners.add(new PartnerDto(acc.getId(), acc.getUsername(), acc.getDisplayName()));
                }
            }
            partners.sort(Comparator.comparing(PartnerDto::displayName, String.CASE_INSENSITIVE_ORDER));
        } catch (GatewayCheckException ignored) {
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