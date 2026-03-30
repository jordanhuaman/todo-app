package jordan.backend.todo_list_spring.todo.domain.event;

import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;

import java.time.Instant;

public class TodoCompletedEvent extends DomainEvent {
    private final String ownerId;
    private final Instant completedAt;

    public TodoCompletedEvent(String todoId, String ownerId, Instant completedAt) {
        super("todo.completed", todoId);
        this.ownerId = ownerId;
        this.completedAt = completedAt;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
