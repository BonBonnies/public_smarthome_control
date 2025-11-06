package com.example.smarthome.device;

import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceService {

    private final Map<String, Device> devices = new ConcurrentHashMap<>();

    public DeviceService() {
        // seed initial devices
        devices.put("light-1", new LightDevice("light-1", "Living Room Light"));
        devices.put("thermo-1", new ThermostatDevice("thermo-1", "Hallway Thermostat"));
        devices.put("door-1", new DoorLockDevice("door-1", "Front Door"));
    }

    public Collection<Device> getAll() {
        return devices.values();
    }

    public Device get(String id) {
        return devices.get(id);
    }

    public void update(Device device) {
        devices.put(device.getId(), device);
    }
}
