package com.example.smarthome;

import com.example.smarthome.command.DeviceCommand;
import com.example.smarthome.command.DeviceCommandService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class DeviceCommandServiceTest {

    private DeviceCommandService svc;

    @BeforeEach
    void setup() {
        // fresh in-memory service for every test
        svc = new DeviceCommandService();
    }

    @Test
    void create_and_get_work() {
        var c1 = new DeviceCommand("light-1", "TURN_ON", Map.of("on", true));
        svc.create(c1);

        var found = svc.get(c1.getId());
        assertNotNull(found);
        assertEquals("light-1", found.getDeviceId());
        assertEquals("TURN_ON", found.getAction());
        assertEquals(Map.of("on", true), found.getPayload());
        assertEquals(DeviceCommand.Status.PENDING, found.getStatus());
    }

    @Test
    void getAll_is_sorted_newest_first() throws InterruptedException {
        var c1 = new DeviceCommand("light-1", "TURN_OFF", Map.of("on", false));
        Thread.sleep(2); // make timestamps distinct
        var c2 = new DeviceCommand("light-1", "TURN_ON", Map.of("on", true));

        svc.create(c1);
        svc.create(c2);

        var all = svc.getAll();
        assertEquals(2, all.size());
        assertEquals(c2.getId(), all.get(0).getId());
        assertEquals(c1.getId(), all.get(1).getId());
    }

    @Test
    void getPending_returns_only_pending_oldest_first() {
        var p1 = new DeviceCommand("light-1", "TURN_ON", Map.of("on", true));
        var p2 = new DeviceCommand("door-1", "LOCK", Map.of());
        var done = new DeviceCommand("thermo-1", "SET_TEMP", Map.of("targetTemp", 22));
        done.setStatus(DeviceCommand.Status.SUCCESS);

        svc.create(p1);
        svc.create(p2);
        svc.create(done);

        var pending = svc.getPending();
        assertEquals(2, pending.size());
        assertEquals(DeviceCommand.Status.PENDING, pending.get(0).getStatus());
        assertEquals(DeviceCommand.Status.PENDING, pending.get(1).getStatus());
    }

    @Test
    void update_persists_changes() {
        var cmd = new DeviceCommand("door-1", "UNLOCK", Map.of());
        svc.create(cmd);

        cmd.setStatus(DeviceCommand.Status.FAILED);
        cmd.setMessage("hw timeout");
        svc.update(cmd);

        var reloaded = svc.get(cmd.getId());
        assertEquals(DeviceCommand.Status.FAILED, reloaded.getStatus());
        assertEquals("hw timeout", reloaded.getMessage());
    }

    @Test
    void getByDevice_filters_and_sorts_newest_first() {
        var a = new DeviceCommand("light-1", "TURN_OFF", Map.of("on", false));
        var b = new DeviceCommand("light-1", "TURN_ON", Map.of("on", true));
        var c = new DeviceCommand("light-2", "TURN_ON", Map.of("on", true));

        svc.create(a);
        svc.create(b);
        svc.create(c);

        var list = svc.getByDevice("light-1");
        assertEquals(2, list.size());
        assertEquals(b.getId(), list.get(0).getId());
        assertEquals(a.getId(), list.get(1).getId());
    }

    @Test
    void concurrent_creates_are_not_lost() throws InterruptedException {
        var pool = Executors.newFixedThreadPool(8);
        int N = 200;
        CountDownLatch latch = new CountDownLatch(N);

        for (int i = 0; i < N; i++) {
            pool.submit(() -> {
                try {
                    var cmd = new DeviceCommand("dev", "NOOP", Map.of("i", Math.random()));
                    svc.create(cmd);
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        pool.shutdown();

        assertEquals(N, svc.getAll().size());
    }
}
