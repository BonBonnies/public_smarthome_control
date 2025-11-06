package com.example.smarthome.api;

import com.example.smarthome.device.DeviceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final MessageChannel mqttOutboundChannel;
    private final ObjectMapper mapper = new ObjectMapper();

    public DeviceController(DeviceService deviceService,
                            MessageChannel mqttOutboundChannel) {
        this.deviceService = deviceService;
        this.mqttOutboundChannel = mqttOutboundChannel;
    }

    @GetMapping
    public Object all() {
        return deviceService.getAll();
    }

    @PostMapping("/{id}/commands")
    public ResponseEntity<?> command(@PathVariable String id,
                                     @RequestBody Map<String, Object> body) throws Exception {
        if (deviceService.get(id) == null) {
            return ResponseEntity.notFound().build();
        }

        // publish to per-device command topic
        String topic = "smarthome/" + id + "/cmd";
        String json = mapper.writeValueAsString(body);

        mqttOutboundChannel.send(
                MessageBuilder.withPayload(json)
                        .setHeader("mqtt_topic", topic)
                        .build()
        );

        // return ACCEPTED – will be reflected back via MQTT state
        return ResponseEntity.accepted().build();
    }
}
