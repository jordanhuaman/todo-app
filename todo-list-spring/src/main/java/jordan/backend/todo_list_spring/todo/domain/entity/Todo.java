package jordan.backend.todo_list_spring.todo.domain.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Todo {

    private Long id;
    private String title;
    private Boolean completed;

    public Todo() {}

    public Todo(Long id, String title, Boolean completed) {
        this.id = id;
        this.title = title;
        this.completed = completed;
    }

    public static Todo fromPrimitives(String title){
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setCompleted(true);
        return todo;
    }
}
