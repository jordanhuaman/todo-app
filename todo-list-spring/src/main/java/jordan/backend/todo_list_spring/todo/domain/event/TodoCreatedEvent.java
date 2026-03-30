package jordan.backend.todo_list_spring.todo.domain.event;

import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.vo.Priority;

import java.time.LocalDate;

public class TodoCreatedEvent extends DomainEvent {
    private final String ownerId;
    private final String title;
    private final Priority priority;
    private final LocalDate dueDate;

    public TodoCreatedEvent(String todoId, String ownerId, String title, Priority priority, LocalDate dueDate) {
        super("todo.created", todoId);
        this.ownerId = ownerId;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}
