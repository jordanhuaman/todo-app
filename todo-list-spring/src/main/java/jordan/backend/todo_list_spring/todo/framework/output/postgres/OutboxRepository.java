package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.OutboxEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface OutboxRepository extends ReactiveCrudRepository<OutboxEntity, Long> {
    Flux<OutboxEntity> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();
}
