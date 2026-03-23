package jordan.backend.todo_list_spring.todo.application.usecase;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import reactor.core.publisher.Flux;

public interface FindAllTodoUseCase {
    Flux<Todo> findAll();
}
