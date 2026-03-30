package jordan.backend.todo_list_spring.todo.domain.policy;

import jordan.backend.todo_list_spring.todo.domain.vo.Priority;

import java.time.LocalDate;

public final class DueDateReminderPolicy {

    public int daysBeforeReminder(Priority priority) {
        return switch (priority) {
            case CRITICAL -> 3;
            case HIGH -> 2;
            case MEDIUM -> 1;
            case LOW -> 0;
        };
    }

    public LocalDate calculateReminderDate(LocalDate dueDate, Priority priority) {
        if (dueDate == null) return null;
        
        int daysBefore = daysBeforeReminder(priority);
        if (daysBefore == 0) return null;
        
        return dueDate.minusDays(daysBefore);
    }
}
