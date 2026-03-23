package jordan.backend.todo_list_spring.todo.framework.output.postgres.entity;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Table("todo")
public class TodoEntity {

    @Id
    private Long id;
    private String title;
    private Boolean completed;

    public TodoEntity() {}

    public TodoEntity(Long id, String title, Boolean completed) {
        this.id = id;
        this.title = title;
        this.completed = completed;
    }

    public Todo toDomain() {
        return new Todo(id, title, completed);
    }

    public static TodoEntity fromDomain(Todo todo) {
        return new TodoEntity(todo.getId(), todo.getTitle(), todo.getCompleted());
    }
}
