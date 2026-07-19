package com.paymentservice.infrastructure.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.paymentservice.application.message.WalletNotificationMessage;
import com.paymentservice.application.port.out.WalletNotificationPublisherPort;

@Component
public class RabbitMqWalletNotificationPublisher
        implements WalletNotificationPublisherPort {

    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;
    private final String routingKey;

    public RabbitMqWalletNotificationPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${messaging.wallet-notification.exchange}")
            String exchangeName,
            @Value("${messaging.wallet-notification.routing-key}")
            String routingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }

    @Override
    public void publish(WalletNotificationMessage message) {
        rabbitTemplate.convertAndSend(
                exchangeName,
                routingKey,
                message
        );
    }
}