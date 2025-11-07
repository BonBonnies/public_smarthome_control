package com.example.smarthome.device;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = LightDevice.class, name = "LIGHT"),
        @JsonSubTypes.Type(value = ThermostatDevice.class, name = "THERMOSTAT"),
        @JsonSubTypes.Type(value = DoorLockDevice.class, name = "DOOR_LOCK")
})
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public abstract class Device {
    protected String id;
    protected String name;
    protected String room;
}
