package jordan.backend.todo_list_spring.todo.framework.output.postgres.entity;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo_Assignments;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Getter
@Table("todo_assignments")
public class TodoAssignmentsEntity {

    @Id
    private Long id;
    private UUID userId;
    private Long todoId;
    private Instant createdAt;
    private Instant updatedAt;

    public TodoAssignmentsEntity() {
    }

    public TodoAssignmentsEntity(Long id, UUID userId, Long todoId, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.todoId = todoId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Todo_Assignments toDomain() {
        Todo_Assignments assignment = new Todo_Assignments();
        assignment.setId(this.id);
        assignment.setUserId(this.userId);
        assignment.setCreatedAt(this.createdAt);
        assignment.setUpdatedAt(this.updatedAt);
        return assignment;
    }

    public static TodoAssignmentsEntity fromDomain(Todo_Assignments assignment) {
        return new TodoAssignmentsEntity(
            assignment.getId(),
            assignment.getUserId(),
            assignment.getTodo() != null ? assignment.getTodo().getId() : null,
            assignment.getCreatedAt(),
            assignment.getUpdatedAt()
        );
    }
}
