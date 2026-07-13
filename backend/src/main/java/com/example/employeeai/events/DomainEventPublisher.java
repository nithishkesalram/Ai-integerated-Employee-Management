package com.example.employeeai.events;

public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
