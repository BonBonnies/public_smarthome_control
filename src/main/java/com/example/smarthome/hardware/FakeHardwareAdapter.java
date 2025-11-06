package com.example.smarthome.hardware;

import com.example.smarthome.command.DeviceCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FakeHardwareAdapter {

    private static final Logger log = LoggerFactory.getLogger(FakeHardwareAdapter.class);

    public boolean sendToDevice(DeviceCommand cmd) {
        log.info("SENDING TO DEVICE [{}]: action={}, payload={}", cmd.getDeviceId(), cmd.getAction(), cmd.getPayload());
        // 15% chance to fail
        if (Math.random() < 0.15) {
            log.warn("DEVICE [{}] not reachable", cmd.getDeviceId());
            return false;
        }
        return true;
    }

}
