package com.example.smarthome;

import com.example.smarthome.command.DeviceCommand;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeviceCommandJsonTest {

    // this is the ONLY mapper we use in this test
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void deviceCommand_can_roundtrip_via_json() throws Exception {
        var original = new DeviceCommand("thermo-1", "SET_TEMP", Map.of("targetTemp", 22));
        original.setStatus(DeviceCommand.Status.IN_PROGRESS);
        original.setMessage("pushed to hardware");

        // serialize
        String json = MAPPER.writeValueAsString(original);

        // deserialize
        DeviceCommand restored = MAPPER.readValue(json, DeviceCommand.class);

        // assertions
        assertEquals(original.getDeviceId(), restored.getDeviceId());
        assertEquals(original.getAction(), restored.getAction());
        assertEquals(original.getPayload(), restored.getPayload());
        assertEquals(original.getStatus(), restored.getStatus());
        assertEquals(original.getMessage(), restored.getMessage());
        assertNotNull(restored.getCreatedAt());
    }
}
