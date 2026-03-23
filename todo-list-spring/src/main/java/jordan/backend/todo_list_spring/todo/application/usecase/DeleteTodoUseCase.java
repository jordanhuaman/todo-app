package jordan.backend.todo_list_spring.todo.application.usecase;

import reactor.core.publisher.Mono;

public interface DeleteTodoUseCase {
    Mono<Long> deleteTodo(Long id);
}
