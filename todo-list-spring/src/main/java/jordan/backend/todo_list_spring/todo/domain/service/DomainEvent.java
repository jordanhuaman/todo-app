package jordan.backend.todo_list_spring.todo.domain.service;

import java.time.Instant;
import java.util.UUID;

public abstract class DomainEvent {
    protected final String eventId;
    protected final String eventType;
    protected final Instant occurredOn;
    protected final String aggregateId;

    protected DomainEvent(String eventType, String aggregateId) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.occurredOn = Instant.now();
        this.aggregateId = aggregateId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public Instant getOccurredOn() {
        return occurredOn;
    }

    public String getAggregateId() {
        return aggregateId;
    }
}
