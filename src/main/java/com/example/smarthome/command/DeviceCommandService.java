package com.example.smarthome.command;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceCommandService {

    private final Map<String, DeviceCommand> commands = new ConcurrentHashMap<>();

    public DeviceCommand create(DeviceCommand cmd) {
        commands.put(cmd.getId(), cmd);
        return cmd;
    }

    public DeviceCommand get(String id) {
        return commands.get(id);
    }

    public List<DeviceCommand> getAll() {
        return commands.values().stream()
                .sorted(Comparator.comparing(DeviceCommand::getCreatedAt).reversed())
                .toList();
    }

    public List<DeviceCommand> getPending() {
        return commands.values().stream()
                .filter(c -> c.getStatus() == DeviceCommand.Status.PENDING)
                .sorted(Comparator.comparing(DeviceCommand::getCreatedAt))
                .toList();
    }

    public List<DeviceCommand> getByDevice(String deviceId) {
        return commands.values().stream()
                .filter(c -> Objects.equals(deviceId, c.getDeviceId()))
                .sorted(Comparator.comparing(DeviceCommand::getCreatedAt).reversed())
                .toList();
    }

    public void update(DeviceCommand cmd) {
        commands.put(cmd.getId(), cmd);
    }

    public void delete(String id) {
        commands.remove(id);
    }
}
