package jordan.backend.todo_list_spring.todo.application.usecase;

import reactor.core.publisher.Mono;

public interface CreateTodoUseCase {
    Mono<String> createTodo(String title, String ownerId);
}
