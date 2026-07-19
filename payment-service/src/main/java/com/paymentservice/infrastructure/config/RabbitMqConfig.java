package com.paymentservice.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public Queue walletNotificationQueue(
            @Value("${messaging.wallet-notification.queue}")
            String queueName
    ) {
        return new Queue(queueName, true);
    }

    @Bean
    public DirectExchange walletNotificationExchange(
            @Value("${messaging.wallet-notification.exchange}")
            String exchangeName
    ) {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Binding walletNotificationBinding(
            Queue walletNotificationQueue,
            DirectExchange walletNotificationExchange,
            @Value("${messaging.wallet-notification.routing-key}")
            String routingKey
    ) {
        return BindingBuilder
                .bind(walletNotificationQueue)
                .to(walletNotificationExchange)
                .with(routingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}