package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoReadModel;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface TodoProjectionRepository extends ReactiveCrudRepository<TodoReadModel, Long> {
    Flux<TodoReadModel> findByOwnerId(UUID ownerId);
    Flux<TodoReadModel> findAll();
}
