package com.example.smarthome.device;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DoorLockDevice extends Device {

    private boolean locked = true;

    public DoorLockDevice(String id, String name, String room) {
        super(id, name, room);
    }
}