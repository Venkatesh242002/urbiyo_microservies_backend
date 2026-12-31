package com.vlr.customer.messaging;

import com.vlr.customer.services.CustomerService;
import com.vlr.events.UserRegisteredEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserRegisteredListener {

    private final CustomerService customerService;

    @KafkaListener(
        topics = "${app.kafka.topics.user-registered:user.registered}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleUserRegistered(
            UserRegisteredEvent event
    ) {

        log.info(
                "Received registration event for userId={}",
                event.userId()
        );

        customerService.createCustomer(event);

        log.info(
                "Customer profile processed for userId={}",
                event.userId()
        );
    }
}