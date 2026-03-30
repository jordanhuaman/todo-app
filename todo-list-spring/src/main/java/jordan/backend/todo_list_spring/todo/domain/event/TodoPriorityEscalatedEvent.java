package jordan.backend.todo_list_spring.todo.domain.event;

import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.vo.Priority;

public class TodoPriorityEscalatedEvent extends DomainEvent {
    private final Priority oldPriority;
    private final Priority newPriority;

    public TodoPriorityEscalatedEvent(String todoId, Priority oldPriority, Priority newPriority) {
        super("todo.priority_escalated", todoId);
        this.oldPriority = oldPriority;
        this.newPriority = newPriority;
    }

    public Priority getOldPriority() {
        return oldPriority;
    }

    public Priority getNewPriority() {
        return newPriority;
    }
}
