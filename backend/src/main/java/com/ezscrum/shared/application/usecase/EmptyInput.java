package com.ezscrum.shared.application.usecase;

public record EmptyInput() implements Input {
    public static final EmptyInput INSTANCE = new EmptyInput();
}