package com.vlr.auth.model;

import com.vlr.events.UserRegisteredEvent;

import jakarta.persistence.*;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "auth_outbox_events",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_outbox_event_id",
            columnNames = "event_id"
        )
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthOutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private String topic;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    private String firstName;
    private String lastName;
    private String email;
    private String mobile;

    @Column(nullable = false)
    private Instant registeredAt;

    @Column(nullable = false)
    private boolean published;

    private Instant createdAt;
    private Instant publishedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public static AuthOutboxEvent from(
            UserRegisteredEvent event,
            String topic
    ) {
        return AuthOutboxEvent.builder()
                .eventId(event.eventId())
                .topic(topic)
                .userId(event.userId())
                .firstName(event.firstName())
                .lastName(event.lastName())
                .email(event.email())
                .mobile(event.mobile())
                .registeredAt(event.registeredAt())
                .published(false)
                .build();
    }

    public UserRegisteredEvent toEvent() {
        return new UserRegisteredEvent(
                eventId,
                userId,
                firstName,
                lastName,
                email,
                mobile,
                registeredAt
        );
    }
}