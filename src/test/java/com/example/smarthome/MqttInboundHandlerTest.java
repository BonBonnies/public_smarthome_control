package com.example.smarthome;

import com.example.smarthome.device.DeviceService;
import com.example.smarthome.device.LightDevice;
import com.example.smarthome.mqtt.MqttInboundHandler;
import com.example.smarthome.ws.DeviceEventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.support.MessageBuilder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MqttInboundHandlerTest {

    @Test
    void updatesLightAndPublishes() {
        // arrange
        DeviceService deviceService = mock(DeviceService.class);
        DeviceEventPublisher publisher = mock(DeviceEventPublisher.class);
        MqttInboundHandler handler = new MqttInboundHandler(deviceService, publisher);

        LightDevice light = new LightDevice("light-1", "Living Room Light", "Living Room");
        when(deviceService.get("light-1")).thenReturn(light);

        var msg = MessageBuilder
                .withPayload("{\"on\":true,\"brightness\":60}")
                .setHeader("mqtt_receivedTopic", "smarthome/light-1/state")
                .build();

        // act
        handler.handle(msg);

        // assert
        assertTrue(light.isOn());
        assertEquals(60, light.getBrightness());

        // acknowledge BOTH calls on deviceService
        verify(deviceService).get("light-1");
        verify(deviceService).update(light);

        // publisher should be called once
        verify(publisher).publishDeviceUpdate(light);
        verifyNoMoreInteractions(publisher);   // only publisher needs "no more"
    }

    @Test
    void ignoresUnknownDevice() {
        DeviceService deviceService = mock(DeviceService.class);
        DeviceEventPublisher publisher = mock(DeviceEventPublisher.class);
        MqttInboundHandler handler = new MqttInboundHandler(deviceService, publisher);

        when(deviceService.get("ghost-1")).thenReturn(null);

        var msg = MessageBuilder
                .withPayload("{\"on\":true}")
                .setHeader("mqtt_receivedTopic", "smarthome/ghost-1/state")
                .build();

        handler.handle(msg);

        verify(deviceService).get("ghost-1");
        verifyNoMoreInteractions(deviceService);
        verifyNoInteractions(publisher);
    }
}