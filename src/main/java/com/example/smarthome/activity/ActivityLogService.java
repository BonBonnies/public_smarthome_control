package com.example.smarthome.activity;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;

@Service
public class ActivityLogService {

    private final LinkedList<Activity> events = new LinkedList<>();

    public void log(String message) {
        events.addFirst(new Activity(Instant.now(), message));
        if (events.size() > 50) {
            events.removeLast();
        }
    }

    public List<Activity> recent() {
        return List.copyOf(events);
    }

    public record Activity(Instant at, String message) {}
}
