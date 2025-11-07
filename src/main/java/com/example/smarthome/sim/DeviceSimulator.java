package com.example.smarthome.sim;

import com.example.smarthome.command.DeviceCommand;
import com.example.smarthome.command.DeviceCommandService;
import com.example.smarthome.device.*;
import com.example.smarthome.hardware.FakeHardwareAdapter;
import com.example.smarthome.ws.DeviceEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DeviceSimulator {

    private final DeviceService deviceService;
    private final DeviceCommandService commandService;
    private final DeviceEventPublisher eventPublisher;
    private final FakeHardwareAdapter hardware;

    public DeviceSimulator(DeviceService deviceService,
                           DeviceCommandService commandService,
                           DeviceEventPublisher eventPublisher,
                           FakeHardwareAdapter hardware) {
        this.deviceService = deviceService;
        this.commandService = commandService;
        this.eventPublisher = eventPublisher;
        this.hardware = hardware;
    }

    @Scheduled(fixedRate = 2000)
    public void processCommands() {
        for (DeviceCommand cmd : commandService.getPending()) {
            cmd.setStatus(DeviceCommand.Status.IN_PROGRESS);
            commandService.update(cmd);

            boolean sent = hardware.sendToDevice(cmd);
            if (!sent) {
                cmd.setStatus(DeviceCommand.Status.FAILED);
                cmd.setMessage("hardware adapter failed");
                commandService.update(cmd);
                continue;
            }

            applyCommand(cmd);
            cmd.setStatus(DeviceCommand.Status.SUCCESS);
            commandService.update(cmd);
        }
    }

    private void applyCommand(DeviceCommand cmd) {
        Device d = deviceService.get(cmd.getDeviceId());
        if (d == null) return;

        Map<String, Object> body = cmd.getPayload();

        switch (d) {
            case LightDevice light -> {
                if (body.containsKey("on")) {
                    light.setOn((Boolean) body.get("on"));
                }
                if (body.containsKey("brightness")) {
                    light.setBrightness((Integer) body.get("brightness"));
                }
            }
            case ThermostatDevice thermo -> {
                if (body.containsKey("targetTemp")) {
                    Number n = (Number) body.get("targetTemp");
                    thermo.setTargetTemp(n.doubleValue());
                }
            }
            case DoorLockDevice door -> {
                if (body.containsKey("locked")) {
                    door.setLocked((Boolean) body.get("locked"));
                }
            }
            default -> { }
        }

        // persist + push to UI
        deviceService.save(d);
        eventPublisher.publishDeviceUpdate(d);
    }
}