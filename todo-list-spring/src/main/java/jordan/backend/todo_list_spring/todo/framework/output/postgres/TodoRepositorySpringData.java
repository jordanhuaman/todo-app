package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TodoRepositorySpringData extends ReactiveCrudRepository<TodoEntity, Long> {
    @Query("UPDATE todo SET title = :title WHERE id = :id")
    Mono<Void> updateTodo(Long id, String title);

    Flux<TodoEntity> findAllByOwnerId(String ownerId);

    Mono<Long> countActiveByOwnerId(String ownerId);

    @Query("SELECT * FROM todo WHERE due_date < CURRENT_DATE AND state != 'DONE' AND state != 'CANCELLED'")
    Flux<TodoEntity> findAllOverdue();
}
