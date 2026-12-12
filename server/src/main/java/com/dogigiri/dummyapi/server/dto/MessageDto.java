package com.dogigiri.dummyapi.server.dto;

import java.time.Instant;

public class MessageDto {
    private String service;
    private String message;
    private Instant timestamp;

    public MessageDto() {
    }

    public MessageDto(String service, String message, Instant timestamp) {
        this.service = service;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        var sb = new com.tosan.tools.tostring.ToStringBuilderImpl(this);
        sb.append("service", service);
        sb.leftEncryptedAppend("message", message);
        sb.append("timestamp", timestamp);
        return sb.toString();
    }
}
