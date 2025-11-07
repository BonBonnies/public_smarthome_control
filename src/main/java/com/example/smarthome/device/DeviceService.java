package com.example.smarthome.device;

import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceService {

    // in-memory "device registry"
    private final Map<String, Device> devices = new ConcurrentHashMap<>();

    public DeviceService() {
        // seed demo devices
        devices.put("light-1",
                new LightDevice("light-1", "Living Room Light", "Living Room"));
        devices.put("thermo-1",
                new ThermostatDevice("thermo-1", "Hallway Thermostat", "Hallway"));
        devices.put("door-1",
                new DoorLockDevice("door-1", "Front Door", "Entry"));
    }

    public Collection<Device> getAll() {
        return devices.values();
    }

    public Device get(String id) {
        return devices.get(id);
    }

    /**
     * Create or replace a device from API.
     */
    public void save(Device device) {
        devices.put(device.getId(), device);
    }

    /**
     * Used by inbound stuff (MQTT) to refresh the digital twin from external state.
     * Right now it's the same as save(), but keeping a separate method makes intent clear.
     */
    public void update(Device device) {
        devices.put(device.getId(), device);
    }

    public void delete(String id) {
        devices.remove(id);
    }
}