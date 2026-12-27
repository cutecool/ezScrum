package com.ezscrum.attachfile.adapter.out.persistence.repository;

/**
 * Projection used exclusively when streaming or downloading an attachment's binary content.
 */
public interface AttachFileContentProjection {
    String getFileName();
    byte[] getContent();
}
