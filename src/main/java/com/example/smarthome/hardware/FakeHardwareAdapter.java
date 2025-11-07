package com.example.smarthome.hardware;

import com.example.smarthome.command.DeviceCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fake adapter that simulates talking to hardware (MQTT/bridge/etc).
 */
@Component
public class FakeHardwareAdapter {

    private static final Logger log = LoggerFactory.getLogger(FakeHardwareAdapter.class);
    private static final double FAILURE_RATE = 0.15;

    public boolean sendToDevice(DeviceCommand cmd) {
        log.info("hardware: device={} action={} payload={}",
                cmd.getDeviceId(), cmd.getAction(), cmd.getPayload());

        if (Math.random() < FAILURE_RATE) {
            log.warn("hardware: device {} not reachable", cmd.getDeviceId());
            return false;
        }

        return true;
    }
}
