package jordan.backend.todo_list_spring.todo.application.usecase;

public interface AssignUserCommand {
    void execute(String todoId, String userId, String role);
}
