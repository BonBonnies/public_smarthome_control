package com.example.smarthome.mqtt;

import com.example.smarthome.device.DeviceService;
import com.example.smarthome.device.LightDevice;
import com.example.smarthome.device.ThermostatDevice;
import com.example.smarthome.ws.DeviceEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.Map;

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
    public void handle(Message<String> message) throws Exception {
        String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
        String payload = message.getPayload();

        // topic pattern: smarthome/{deviceId}/state
        String[] parts = topic.split("/");
        String deviceId = parts[1];

        Map<String, Object> state = mapper.readValue(payload, Map.class);
        var device = deviceService.get(deviceId);
        if (device == null) return;

        // merge state into twin
        if (device instanceof LightDevice light) {
            if (state.containsKey("on")) light.setOn((Boolean) state.get("on"));
            if (state.containsKey("brightness")) light.setBrightness((Integer) state.get("brightness"));
        } else if (device instanceof ThermostatDevice thermo) {
            if (state.containsKey("currentTemp")) {
                thermo.setCurrentTemp(((Number) state.get("currentTemp")).doubleValue());
            }
            if (state.containsKey("heatingOn")) {
                thermo.setHeatingOn((Boolean) state.get("heatingOn"));
            }
        }
        // save + broadcast
        deviceService.update(device);
        publisher.publishDeviceUpdate(device);
    }
}