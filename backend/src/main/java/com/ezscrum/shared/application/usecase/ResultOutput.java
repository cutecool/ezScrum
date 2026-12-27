package com.ezscrum.shared.application.usecase;

public class ResultOutput<T> implements Output {

    private T result;

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }
}