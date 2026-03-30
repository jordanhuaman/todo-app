package jordan.backend.todo_list_spring.todo.domain.dto.in;

import java.time.LocalDate;

public record CreateTodoCommand(
    String requestId,
    String ownerId,
    String title,
    String priority,
    LocalDate dueDate
) {}
