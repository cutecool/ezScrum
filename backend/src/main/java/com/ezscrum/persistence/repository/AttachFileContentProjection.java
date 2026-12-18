package com.ezscrum.persistence.repository;

/**
 * Projection used exclusively when streaming or downloading an attachment's binary content.
 */
public interface AttachFileContentProjection {
    String getFileName();
    byte[] getContent();
}
