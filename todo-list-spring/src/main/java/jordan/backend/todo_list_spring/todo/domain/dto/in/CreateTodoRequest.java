package jordan.backend.todo_list_spring.todo.domain.dto.in;

import java.time.LocalDate;

public record CreateTodoRequest(
    String title, 
    String ownerId,
    String priority,
    LocalDate dueDate
) {}
