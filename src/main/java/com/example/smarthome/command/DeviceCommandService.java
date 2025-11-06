package com.example.smarthome.command;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceCommandService {

    // store by id
    private final Map<String, DeviceCommand> commands = new ConcurrentHashMap<>();

    public DeviceCommand create(DeviceCommand cmd) {
        commands.put(cmd.getId(), cmd);
        return cmd;
    }

    public List<DeviceCommand> getAll() {
        return new ArrayList<>(commands.values());
    }

    public List<DeviceCommand> getPending() {
        return commands.values().stream()
                .filter(c -> c.getStatus() == DeviceCommand.Status.PENDING)
                .toList();
    }

    public void update(DeviceCommand cmd) {
        commands.put(cmd.getId(), cmd);
    }
}
