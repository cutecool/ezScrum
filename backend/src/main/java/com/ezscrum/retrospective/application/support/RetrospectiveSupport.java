package com.ezscrum.retrospective.application.support;

import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveGateway;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public final class RetrospectiveSupport {

    private RetrospectiveSupport() {
    }

    public static RetrospectiveObject requireRetrospective(RetrospectiveGateway retrospectiveGateway, long projectId, long retroId) {
        try {
            RetrospectiveObject obj = retrospectiveGateway.get(retroId);
            if (obj == null || obj.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Retrospective not found: " + retroId);
            }
            return obj;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load retrospective: " + e.getMessage(), e);
        }
    }
}