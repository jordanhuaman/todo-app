package jordan.backend.todo_list_spring.todo.application.usecase;

import reactor.core.publisher.Mono;

public interface UpdateTodoUseCase {
    Mono<String> updateTodo(Long id, String title);
}
