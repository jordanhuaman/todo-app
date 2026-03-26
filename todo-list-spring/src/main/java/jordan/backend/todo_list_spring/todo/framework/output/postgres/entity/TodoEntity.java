package jordan.backend.todo_list_spring.todo.framework.output.postgres.entity;

import jordan.backend.todo_list_spring.todo.domain.entity.State;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Getter
@Table("todo")
public class TodoEntity {

    @Id
    private Long id;
    @Column("owner_id")
    private UUID ownerId;
    private String title;
    private Boolean completed;
    private State state;

    public TodoEntity() {
    }

    public TodoEntity(String title, Boolean completed, UUID ownerId, State state) {
        this.title = title;
        this.completed = completed;
        this.ownerId = ownerId;
        this.state = state;
    }

    public Todo toDomain() {
        return new Todo(id, title, completed);
    }

    public static TodoEntity fromDomain(Todo todo) {
        return new TodoEntity(todo.getTitle(), todo.getCompleted(), todo.getOwnerId(), todo.getState());
    }
}
