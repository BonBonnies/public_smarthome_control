package com.example.smarthome.api;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeviceDto {
    public String id;
    public String name;
    public String type;
    public String room;

    // light
    public Boolean on;
    public Integer brightness;

    // thermostat
    public Double currentTemp;
    public Double targetTemp;
    public Boolean heatingOn;

    // door lock
    public Boolean locked;
}
