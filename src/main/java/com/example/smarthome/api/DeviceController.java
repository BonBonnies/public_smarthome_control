package com.example.smarthome.api;

import com.example.smarthome.activity.ActivityLogService;
import com.example.smarthome.device.*;
import com.example.smarthome.ws.DeviceEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final ActivityLogService activityLog;
    private final DeviceEventPublisher eventPublisher;

    public DeviceController(DeviceService deviceService,
                            ActivityLogService activityLog,
                            DeviceEventPublisher eventPublisher) {
        this.deviceService = deviceService;
        this.activityLog = activityLog;
        this.eventPublisher = eventPublisher;
    }

    @GetMapping
    public List<DeviceDto> all() {
        Collection<Device> devices = deviceService.getAll();
        return devices.stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceDto> one(@PathVariable String id) {
        Device d = deviceService.get(id);
        if (d == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toDto(d));
    }

    @PostMapping
    public ResponseEntity<DeviceDto> create(@RequestBody CreateDeviceRequest req) {
        if (req.id == null || req.id.isBlank()
                || req.type == null || req.type.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        if (deviceService.get(req.id) != null) {
            return ResponseEntity.status(409).build();
        }

        String type = req.type.toUpperCase();
        String name = (req.name == null || req.name.isBlank()) ? "New " + type : req.name;

        Device newDevice;
        switch (type) {
            case "LIGHT" -> newDevice = new LightDevice(req.id, name, req.room);
            case "THERMOSTAT" -> newDevice = new ThermostatDevice(req.id, name, req.room);
            case "DOOR_LOCK" -> newDevice = new DoorLockDevice(req.id, name, req.room);
            default -> {
                return ResponseEntity.badRequest().build();
            }
        }

        deviceService.save(newDevice);
        activityLog.log("Added device " + name + " (" + type + ")");
        eventPublisher.publishDeviceUpdate(newDevice);

        return ResponseEntity.ok(toDto(newDevice));
    }

    @PostMapping("/{id}/commands")
    public ResponseEntity<DeviceDto> command(@PathVariable String id,
                                             @RequestBody Map<String, Object> body) {
        Device d = deviceService.get(id);
        if (d == null) {
            return ResponseEntity.notFound().build();
        }

        boolean changed = false;
        String activityMsg = null;

        switch (d) {
            case LightDevice light -> {
                if (body.containsKey("on")) {
                    boolean on = (Boolean) body.get("on");
                    light.setOn(on);
                    changed = true;
                    activityMsg = light.getName() + " " + (on ? "on" : "off");
                }
                if (body.containsKey("brightness")) {
                    int b = ((Number) body.get("brightness")).intValue();
                    light.setBrightness(b);
                    changed = true;
                    activityMsg = light.getName() + " brightness → " + b;
                }
            }
            case ThermostatDevice t -> {
                if (body.containsKey("targetTemp")) {
                    double target = ((Number) body.get("targetTemp")).doubleValue();
                    t.setTargetTemp(target);
                    changed = true;
                    activityMsg = t.getName() + " target → " + target + "°C";
                }
            }
            case DoorLockDevice door -> {
                if (body.containsKey("locked")) {
                    boolean locked = (Boolean) body.get("locked");
                    door.setLocked(locked);
                    changed = true;
                    activityMsg = door.getName() + (locked ? " locked" : " unlocked");
                }
            }
            default -> {
            }
        }

        if (changed) {
            deviceService.save(d);
            activityLog.log(activityMsg);
            eventPublisher.publishDeviceUpdate(d);
        }

        return ResponseEntity.ok(toDto(d));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        Device d = deviceService.get(id);
        if (d == null) {
            return ResponseEntity.notFound().build();
        }
        deviceService.delete(id);
        activityLog.log("Removed device " + d.getName());
        return ResponseEntity.noContent().build();
    }

    private DeviceDto toDto(Device d) {
        DeviceDto dto = new DeviceDto();
        dto.id = d.getId();
        dto.name = d.getName();
        dto.room = d.getRoom();

        switch (d) {
            case LightDevice light -> {
                dto.type = DeviceType.LIGHT.name();
                dto.on = light.isOn();
                dto.brightness = light.getBrightness();
            }
            case ThermostatDevice t -> {
                dto.type = DeviceType.THERMOSTAT.name();
                dto.currentTemp = t.getCurrentTemp();
                dto.targetTemp = t.getTargetTemp();
                dto.heatingOn = t.isHeatingOn();
            }
            case DoorLockDevice door -> {
                dto.type = DeviceType.DOOR_LOCK.name();
                dto.locked = door.isLocked();
            }
            default -> dto.type = "UNKNOWN";
        }
        return dto;
    }
}