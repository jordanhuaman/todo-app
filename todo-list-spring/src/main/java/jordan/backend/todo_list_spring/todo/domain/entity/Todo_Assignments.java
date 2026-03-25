package jordan.backend.todo_list_spring.todo.domain.entity;

import java.time.Instant;
import java.util.UUID;

public class Todo_Assignments {
    private Long id;
    private UUID userId;
    private Todo todo;
    private Instant createdAt;
    private Instant updatedAt;
}
