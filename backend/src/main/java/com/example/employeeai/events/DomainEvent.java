package com.example.employeeai.events;

import java.time.Instant;
import java.util.Map;

public record DomainEvent(
        String type,
        String aggregateType,
        String aggregateId,
        Instant occurredAt,
        Map<String, Object> payload
) {
}
