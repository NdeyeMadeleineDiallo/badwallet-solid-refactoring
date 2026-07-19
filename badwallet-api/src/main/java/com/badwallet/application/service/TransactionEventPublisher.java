package com.badwallet.application.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.badwallet.domain.event.TransactionCompletedEvent;

@Component
public class TransactionEventPublisher {

    private final ApplicationEventPublisher publisher;

    public TransactionEventPublisher(
            ApplicationEventPublisher publisher
    ) {
        this.publisher = publisher;
    }

    public void publish(
            TransactionCompletedEvent event
    ) {
        publisher.publishEvent(event);
    }
}