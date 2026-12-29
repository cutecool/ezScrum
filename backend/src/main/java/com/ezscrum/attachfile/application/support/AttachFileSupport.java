package com.ezscrum.attachfile.application.support;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public final class AttachFileSupport {

    private AttachFileSupport() {
    }

    public static AttachFileObject requireAttachFile(AttachFileGateway attachFileGateway, long projectId, long attachFileId) {
        try {
            AttachFileObject af = attachFileGateway.get(attachFileId);
            if (af == null || af.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Attach file not found: " + attachFileId);
            }
            return af;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load attach file: " + e.getMessage(), e);
        }
    }
}