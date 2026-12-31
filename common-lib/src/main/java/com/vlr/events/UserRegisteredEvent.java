package com.vlr.events;

import java.time.Instant;

public record UserRegisteredEvent(

        String eventId,
        Long userId,

        String firstName,
        String lastName,
        String email,
        String mobile,

        Instant registeredAt

) {}