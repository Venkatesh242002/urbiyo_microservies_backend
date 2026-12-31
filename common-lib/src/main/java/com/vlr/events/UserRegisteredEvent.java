package com.vlr.events;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEvent(

        String eventId,
        UUID userId,

        String firstName,
        String lastName,
        String email,
        String mobile,

        Instant registeredAt

) {}