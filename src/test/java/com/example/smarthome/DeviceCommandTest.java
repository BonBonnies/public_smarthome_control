package com.example.smarthome;

import com.example.smarthome.command.DeviceCommand;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeviceCommandTest {

    @Test
    void constructor_sets_all_core_fields() {
        Map<String, Object> payload = Map.of("on", true);

        DeviceCommand cmd = new DeviceCommand("light-1", "TURN_ON", payload);

        // id should be generated
        assertNotNull(cmd.getId(), "id should be generated");

        assertEquals("light-1", cmd.getDeviceId());
        assertEquals("TURN_ON", cmd.getAction());
        assertEquals(payload, cmd.getPayload());
        assertEquals(DeviceCommand.Status.PENDING, cmd.getStatus());
        assertNotNull(cmd.getCreatedAt());

        // createdAt should not be in the future
        assertFalse(cmd.getCreatedAt().isAfter(Instant.now()), "createdAt should be <= now");
    }
}
