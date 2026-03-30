package jordan.backend.todo_list_spring.todo.domain.event;

import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.entity.AssignmentRole;

import java.time.Instant;

public class TodoAssignedEvent extends DomainEvent {
    private final String userId;
    private final AssignmentRole role;
    private final Instant assignedAt;

    public TodoAssignedEvent(String todoId, String userId, AssignmentRole role, Instant assignedAt) {
        super("todo.assigned", todoId);
        this.userId = userId;
        this.role = role;
        this.assignedAt = assignedAt;
    }

    public String getUserId() {
        return userId;
    }

    public AssignmentRole getRole() {
        return role;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }
}
