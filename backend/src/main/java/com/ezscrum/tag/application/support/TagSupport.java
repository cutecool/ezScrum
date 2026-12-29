package com.ezscrum.tag.application.support;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.domain.model.TagObject;

public final class TagSupport {

    private TagSupport() {
    }

    public static TagObject requireTag(TagGateway tagGateway, long projectId, long tagId) {
        try {
            TagObject tag = tagGateway.get(tagId);
            if (tag == null || tag.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Tag not found: " + tagId);
            }
            return tag;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load tag: " + e.getMessage(), e);
        }
    }
}