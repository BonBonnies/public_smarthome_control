package com.example.smarthome;

import com.example.smarthome.command.DeviceCommand;
import com.example.smarthome.command.DeviceCommandService;
import com.example.smarthome.device.DeviceService;
import com.example.smarthome.device.LightDevice;
import com.example.smarthome.hardware.FakeHardwareAdapter;
import com.example.smarthome.sim.DeviceSimulator;
import com.example.smarthome.ws.DeviceEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class DeviceSimulatorTest {

    @Autowired
    DeviceService deviceService;

    @Autowired
    DeviceCommandService commandService;

    @Autowired
    DeviceSimulator simulator;

    // new Spring Boot 3.2+ style mock override
    @MockitoBean
    FakeHardwareAdapter hardware;

    @MockitoBean
    DeviceEventPublisher publisher;

    @BeforeEach
    void setUp() {
        // make sure the device the test uses actually exists
        deviceService.save(new LightDevice("sim-light", "Sim Light", "Lab"));
    }

    @Test
    void processes_pending_command_and_updates_device() {
        // given
        var cmd = new DeviceCommand(
                "sim-light",
                "TURN_ON",
                Map.of("on", true)
        );
        commandService.create(cmd);
        when(hardware.sendToDevice(cmd)).thenReturn(true);

        // when – call the scheduled method directly
        simulator.processCommands();

        // then – command moved to SUCCESS
        var reloaded = commandService.get(cmd.getId());
        assertEquals(DeviceCommand.Status.SUCCESS, reloaded.getStatus());

        // device state changed
        var device = deviceService.get("sim-light");
        assertTrue(((LightDevice) device).isOn());

        // UI notified once
        verify(publisher, times(1)).publishDeviceUpdate(device);
        verifyNoMoreInteractions(publisher);
    }

    @Test
    void marks_command_failed_when_hardware_fails() {
        var cmd = new DeviceCommand(
                "sim-light",
                "TURN_ON",
                Map.of("on", true)
        );
        commandService.create(cmd);
        when(hardware.sendToDevice(cmd)).thenReturn(false);

        simulator.processCommands();

        var reloaded = commandService.get(cmd.getId());
        assertEquals(DeviceCommand.Status.FAILED, reloaded.getStatus());
        assertEquals("hardware adapter failed", reloaded.getMessage());
        verifyNoInteractions(publisher);
    }
}
