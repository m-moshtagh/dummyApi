package com.dogigiri.dummyapi.server.dto;

import java.time.Instant;

public class ApiError {
    private Instant timestamp;
    private int status;
    private String error;
    private String code;
    private String message;
    private String path;

    public ApiError() {
    }

    public ApiError(Instant timestamp, int status, String error, String code, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.code = code;
        this.message = message;
        this.path = path;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        var sb = new com.tosan.tools.tostring.ToStringBuilderImpl(this);
        sb.append("timestamp", timestamp);
        sb.append("status", status);
        sb.append("error", error);
        sb.append("code", code);
        sb.leftEncryptedAppend("message", message);
        sb.semiEncryptedAppend("path", path);
        return sb.toString();
    }
}
