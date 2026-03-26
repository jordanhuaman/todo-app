package jordan.backend.todo_list_spring.todo.domain.dto.in;

public record CreateTodoRequest(String title, String ownerId) {
}
