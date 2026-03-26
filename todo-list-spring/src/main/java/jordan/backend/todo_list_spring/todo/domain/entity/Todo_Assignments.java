package jordan.backend.todo_list_spring.todo.domain.entity;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Todo_Assignments {
    private Long id;
    private UUID userId;
    private Todo todo;
    private Instant createdAt;
    private Instant updatedAt;
}
