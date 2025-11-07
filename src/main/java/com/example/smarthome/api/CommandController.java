package com.example.smarthome.api;

import com.example.smarthome.command.DeviceCommand;
import com.example.smarthome.command.DeviceCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/commands")
public class CommandController {

    private final DeviceCommandService commandService;

    public CommandController(DeviceCommandService commandService) {
        this.commandService = commandService;
    }

    @GetMapping
    public List<DeviceCommand> all() {
        return commandService.getAll();
    }

    @GetMapping("/pending")
    public List<DeviceCommand> pending() {
        return commandService.getPending();
    }

    @GetMapping("/device/{deviceId}")
    public List<DeviceCommand> byDevice(@PathVariable String deviceId) {
        return commandService.getByDevice(deviceId);
    }

    @PostMapping
    public DeviceCommand create(@RequestBody Map<String, Object> body) {
        Object payloadObj = body.getOrDefault("payload", Map.of());
        Map<String, Object> payload = Map.of();

        if (payloadObj instanceof Map<?, ?> map) {
            payload = map.entrySet().stream()
                    .filter(e -> e.getKey() instanceof String)
                    .collect(Collectors.toMap(
                            e -> (String) e.getKey(),
                            Map.Entry::getValue
                    ));
        }

        var cmd = new DeviceCommand(
                (String) body.get("deviceId"),
                (String) body.get("action"),
                payload
        );

        return commandService.create(cmd);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        commandService.delete(id);
        return ResponseEntity.noContent().build();
    }
}