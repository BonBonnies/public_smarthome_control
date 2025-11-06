package com.example.smarthome.api;

import com.example.smarthome.activity.ActivityLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final ActivityLogService log;

    public ActivityController(ActivityLogService log) {
        this.log = log;
    }

    @GetMapping
    public List<ActivityLogService.Activity> all() {
        return log.recent();
    }
}
