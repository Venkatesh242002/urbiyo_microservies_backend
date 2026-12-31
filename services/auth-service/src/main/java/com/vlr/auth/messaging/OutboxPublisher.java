package com.vlr.auth.messaging;

import com.vlr.auth.model.AuthOutboxEvent;
import com.vlr.auth.repository.AuthOutboxEventRepository;
import com.vlr.events.UserRegisteredEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final AuthOutboxEventRepository outboxRepository;

    private final KafkaTemplate<String, UserRegisteredEvent>
            kafkaTemplate;

    @Scheduled(
        fixedDelayString = "${app.outbox.publish-delay-ms:1000}"
    )
    public void publishPendingEvents() {

        List<AuthOutboxEvent> events =
                outboxRepository
                        .findTop50ByPublishedFalseOrderByCreatedAtAsc();

        for (AuthOutboxEvent outboxEvent : events) {

            try {
                UserRegisteredEvent event = outboxEvent.toEvent();

                kafkaTemplate.send(
                        outboxEvent.getTopic(),
                        event.userId().toString(),
                        event
                ).get(10, TimeUnit.SECONDS);

                outboxEvent.setPublished(true);
                outboxEvent.setPublishedAt(Instant.now());

                outboxRepository.save(outboxEvent);

                log.info(
                        "Published UserRegisteredEvent for userId={}",
                        event.userId()
                );

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                log.error(
                        "Kafka publishing interrupted for eventId={}",
                        outboxEvent.getEventId(),
                        exception
                );

                break;

            } catch (Exception exception) {

                log.error(
                        "Failed to publish eventId={}. It will be retried.",
                        outboxEvent.getEventId(),
                        exception
                );

                break;
            }
        }
    }
}