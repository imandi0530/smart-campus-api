package com.smartcampus.model;

public class ErrorMessage {

    private String error;
    private int code;
    private String message;

    public ErrorMessage() {}

    public ErrorMessage(String error, int code, String message) {
        this.error = error;
        this.code = code;
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}