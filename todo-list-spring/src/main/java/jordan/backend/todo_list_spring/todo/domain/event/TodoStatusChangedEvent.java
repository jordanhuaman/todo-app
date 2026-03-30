package jordan.backend.todo_list_spring.todo.domain.event;

import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.entity.State;

public class TodoStatusChangedEvent extends DomainEvent {
    private final State from;
    private final State to;

    public TodoStatusChangedEvent(String todoId, State from, State to) {
        super("todo.status_changed", todoId);
        this.from = from;
        this.to = to;
    }

    public State getFrom() {
        return from;
    }

    public State getTo() {
        return to;
    }
}
