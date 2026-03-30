package jordan.backend.todo_list_spring.todo.application.usecase;

import reactor.core.publisher.Mono;

public interface DeleteTodoUseCase {
    Mono<String> deleteTodo(String id);
}
