package com.example.smarthome;

import com.example.smarthome.command.DeviceCommand;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeviceCommandMutationTest {

    @Test
    void status_and_message_can_be_changed_later() {
        var cmd = new DeviceCommand("door-1", "LOCK", Map.of());

        cmd.setStatus(DeviceCommand.Status.SUCCESS);
        cmd.setMessage("applied by fake hardware");

        assertEquals(DeviceCommand.Status.SUCCESS, cmd.getStatus());
        assertEquals("applied by fake hardware", cmd.getMessage());
    }

    @Test
    void noArgConstructor_is_kept_for_deserialization() {
        // we don't use it directly in app code, but it must exist
        var cmd = new DeviceCommand();
        cmd.setStatus(DeviceCommand.Status.FAILED);
        cmd.setMessage("this came from JSON");

        assertEquals(DeviceCommand.Status.FAILED, cmd.getStatus());
        assertEquals("this came from JSON", cmd.getMessage());
    }
}