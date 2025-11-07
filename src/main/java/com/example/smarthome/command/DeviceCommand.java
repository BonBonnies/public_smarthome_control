package com.example.smarthome.command;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter
public class DeviceCommand {

    public enum Status {
        PENDING,
        IN_PROGRESS,
        SUCCESS,
        FAILED
    }

    private String id;
    private String deviceId;
    private String action;
    private Map<String, Object> payload;
    @Setter
    private Status status;
    private Instant createdAt;
    @Setter
    private String message;

    public DeviceCommand(String deviceId, String action, Map<String, Object> payload) {
        this.id = UUID.randomUUID().toString();
        this.deviceId = deviceId;
        this.action = action;
        this.payload = payload;
        this.status = Status.PENDING;
        this.createdAt = Instant.now();
    }

    @SuppressWarnings("unused")
    public DeviceCommand() {}
}