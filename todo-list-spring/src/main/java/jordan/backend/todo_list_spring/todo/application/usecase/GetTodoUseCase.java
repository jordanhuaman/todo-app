package jordan.backend.todo_list_spring.todo.application.usecase;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import reactor.core.publisher.Mono;

public interface GetTodoUseCase {
    Mono<Todo> getTodo(String id);
}
