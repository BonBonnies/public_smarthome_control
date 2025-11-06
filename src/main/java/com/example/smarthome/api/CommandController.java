package com.example.smarthome.api;

import com.example.smarthome.command.DeviceCommand;
import com.example.smarthome.command.DeviceCommandService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commands")
public class CommandController {

    private final DeviceCommandService commandService;

    public CommandController(DeviceCommandService commandService) {
        this.commandService = commandService;
    }

    @GetMapping
    public List<DeviceCommand> all() {
        return commandService.getAll();
    }
}