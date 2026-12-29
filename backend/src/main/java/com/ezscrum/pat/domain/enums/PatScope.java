package com.ezscrum.pat.domain.enums;

public enum PatScope {
    READ_ONLY("read-only"),
    READ_WRITE("read-write");

    private final String value;

    PatScope(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public boolean canWrite() {
        return this == READ_WRITE;
    }

    public static PatScope parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return READ_ONLY;
        }
        String normalized = raw.trim().toLowerCase().replace('_', '-');
        return switch (normalized) {
            case "read-only", "readonly", "read" -> READ_ONLY;
            case "read-write", "readwrite", "write" -> READ_WRITE;
            default -> throw new IllegalArgumentException("Invalid PAT scope (expected 'read-only' or 'read-write'): " + raw);
        };
    }
}