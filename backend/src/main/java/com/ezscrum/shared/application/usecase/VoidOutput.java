package com.ezscrum.shared.application.usecase;

public final class VoidOutput implements Output {
    public static final VoidOutput INSTANCE = new VoidOutput();

    private VoidOutput() {
    }
}