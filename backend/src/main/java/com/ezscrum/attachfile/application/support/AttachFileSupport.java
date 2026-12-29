package com.ezscrum.attachfile.application.support;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public final class AttachFileSupport {

    private AttachFileSupport() {
    }

    public static AttachFileObject requireAttachFile(AttachFileDao attachFileDao, long projectId, long attachFileId) {
        try {
            AttachFileObject af = attachFileDao.get(attachFileId);
            if (af == null || af.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Attach file not found: " + attachFileId);
            }
            return af;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load attach file: " + e.getMessage(), e);
        }
    }
}