package jordan.backend.todo_list_spring.todo.domain.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Todo {

    private Long id;
    private UUID ownerId;
    private String title;
    private Boolean completed;
    private State state;
    private List<Todo_Assignments> assignments;


    public Todo() {
    }

    public Todo(Long id, String title, Boolean completed) {
        this.id = id;
        this.title = title;
        this.completed = completed;
    }

    public void createTodo(Todo instance, String title, String ownerId) {
        this.setTitle(title);
        this.setOwnerId(UUID.fromString(ownerId));
        this.setCompleted(instance.getCompleted());
        this.setState(State.BACKLOG);
        this.setAssignments(List.<Todo_Assignments>of());
    }

    public static Todo getInstance() {
        return new Todo();
    }
}
