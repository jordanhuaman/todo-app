package jordan.backend.todo_list_spring.todo.domain.policy;

import jordan.backend.todo_list_spring.todo.domain.vo.Priority;

public final class PriorityEscalationPolicy {

    public Priority apply(Priority current, long daysOverdue) {
        if (daysOverdue >= 7) return Priority.CRITICAL;
        if (daysOverdue >= 3) return Priority.HIGH;
        if (daysOverdue >= 1) return Priority.MEDIUM;
        return current;
    }
}
