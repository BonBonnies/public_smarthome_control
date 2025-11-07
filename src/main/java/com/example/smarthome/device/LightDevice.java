package com.example.smarthome.device;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LightDevice extends Device {

    private boolean on = false;
    private int brightness = 100;

    public LightDevice(String id, String name, String room) {
        super(id, name, room);
    }
}
