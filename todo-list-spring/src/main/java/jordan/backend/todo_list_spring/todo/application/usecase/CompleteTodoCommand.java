package jordan.backend.todo_list_spring.todo.application.usecase;

public interface CompleteTodoCommand {
    void execute(String todoId);
}
