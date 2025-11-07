package com.example.smarthome.mqtt;

import com.example.smarthome.device.DeviceService;
import com.example.smarthome.device.LightDevice;
import com.example.smarthome.device.ThermostatDevice;
import com.example.smarthome.ws.DeviceEventPublisher;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class MqttInboundHandler {

    private final ObjectMapper mapper = new ObjectMapper();
    private final DeviceService deviceService;
    private final DeviceEventPublisher publisher;

    public MqttInboundHandler(DeviceService deviceService,
                              DeviceEventPublisher publisher) {
        this.deviceService = deviceService;
        this.publisher = publisher;
    }

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handle(Message<String> message) {
        String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
        String payload = message.getPayload();

        log.info("MQTT IN: topic={} payload={}", topic, payload);

        try {
            // topic pattern: smarthome/{deviceId}/state
            if (topic == null) {
                return;
            }
            String[] parts = topic.split("/");
            if (parts.length < 3) {
                log.warn("MQTT: unexpected topic {}", topic);
                return;
            }
            String deviceId = parts[1];

            Map<String, Object> state = mapper.readValue(
                    payload,
                    new TypeReference<>() {}
            );

            var device = deviceService.get(deviceId);
            if (device == null) {
                log.warn("MQTT: device {} not found, ignoring", deviceId);
                return;
            }

            switch (device) {
                case LightDevice light -> {
                    if (state.containsKey("on")) {
                        light.setOn((Boolean) state.get("on"));
                    }
                    if (state.containsKey("brightness")) {
                        // could be int or double — normalize
                        Object b = state.get("brightness");
                        int brightness = (b instanceof Number n) ? n.intValue() : 100;
                        light.setBrightness(brightness);
                    }
                }
                case ThermostatDevice thermo -> {
                    if (state.containsKey("currentTemp")) {
                        Object ct = state.get("currentTemp");
                        double current = (ct instanceof Number n) ? n.doubleValue() : thermo.getCurrentTemp();
                        thermo.setCurrentTemp(current);
                    }
                    if (state.containsKey("heatingOn")) {
                        thermo.setHeatingOn((Boolean) state.get("heatingOn"));
                    }
                }
                default -> {
                    // no merge rules, just ignore
                }
            }

            // persist + broadcast
            deviceService.update(device);
            publisher.publishDeviceUpdate(device);

            log.info("MQTT applied to device {} and broadcast", deviceId);

        } catch (Exception e) {
            log.warn("MQTT: failed to process inbound message: {}", e.getMessage(), e);
        }
    }
}
