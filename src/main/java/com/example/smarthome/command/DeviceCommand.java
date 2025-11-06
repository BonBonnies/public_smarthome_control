package com.example.smarthome.command;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class DeviceCommand {

    public enum Status {
        PENDING,
        IN_PROGRESS,
        SUCCESS,
        FAILED
    }

    private String id;
    private String deviceId;
    private String action;              // e.g. "SET_LIGHT", "SET_TEMP", "LOCK"
    private Map<String, Object> payload;
    private Status status;
    private Instant createdAt;
    private String message;

    public DeviceCommand(String deviceId, String action, Map<String, Object> payload) {
        this.id = UUID.randomUUID().toString();
        this.deviceId = deviceId;
        this.action = action;
        this.payload = payload;
        this.status = Status.PENDING;
        this.createdAt = Instant.now();
    }

    public DeviceCommand() {}

    // getters/setters...
    public String getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public String getAction() { return action; }
    public Map<String, Object> getPayload() { return payload; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
