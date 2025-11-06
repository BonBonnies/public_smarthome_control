package com.example.smarthome.ws;

import com.example.smarthome.device.Device;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeviceEventPublisher {

    private final SimpMessagingTemplate template;

    public DeviceEventPublisher(SimpMessagingTemplate template) {
        this.template = template;
    }

    public void publishDeviceUpdate(Device device) {
        // broadcast to all subscribers
        template.convertAndSend("/topic/devices", device);
        template.convertAndSend("/topic/devices/" + device.getId(), device);
    }
}
