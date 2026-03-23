package jordan.backend.todo_list_spring.todo.application.ports.output;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TodoRepositoryPort {
    Flux<Todo> findAll();

    Mono<Todo> findById(Long id);

    Mono<Todo> save(Todo todo);

    Mono<Void> deleteById(Long id);

    Mono<Void> update(Long id, String title);
}
