package com.example.smarthome.mqtt;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

@Profile("mqtt")
@Configuration
public class MqttConfig {

    @Value("${mqtt.url:tcp://smarthome-mqtt:1883}")
    private String mqttUrl;

    @Bean
    public DefaultMqttPahoClientFactory mqttClientFactory() {
        var factory = new DefaultMqttPahoClientFactory();
        var options = new MqttConnectOptions();
        options.setServerURIs(new String[]{mqttUrl});
        options.setAutomaticReconnect(true);
        factory.setConnectionOptions(options);
        return factory;
    }

    // inbound: broker -> app
    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageProducer mqttInboundAdapter() {
        var adapter = new MqttPahoMessageDrivenChannelAdapter(
                "smart-home-inbound-client",
                mqttClientFactory(),
                "smarthome/+/state"
        );
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    // outbound: app
    @Bean
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MessageHandler mqttOutbound() {
        var handler = new MqttPahoMessageHandler("smart-home-outbound-client", mqttClientFactory());
        handler.setAsync(true);
        handler.setDefaultTopic("smarthome/commands");
        return handler;
    }
}
