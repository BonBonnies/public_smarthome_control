package com.example.smarthome.device;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ThermostatDevice extends Device {

    private double currentTemp = 21.0;
    private double targetTemp = 22.0;
    private boolean heatingOn = false;

    public ThermostatDevice(String id, String name, String room) {
        super(id, name, room);
    }
}