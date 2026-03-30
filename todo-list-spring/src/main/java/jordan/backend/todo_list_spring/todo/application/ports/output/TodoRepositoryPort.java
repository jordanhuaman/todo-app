package jordan.backend.todo_list_spring.todo.application.ports.output;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TodoRepositoryPort {
    Flux<Todo> findAll();

    Mono<Todo> findById(TodoId id);

    Mono<Todo> save(Todo todo);

    Mono<Void> deleteById(TodoId id);

    Mono<Void> update(TodoId id, String title);
}
