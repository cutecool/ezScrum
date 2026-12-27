package com.ezscrum.shared.application.usecase;

public interface Usecase<I extends Input, O extends Output, E extends UsecaseException> {

    void execute(I input, O output) throws E;
}