package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.repository.TodoRepository;
import jordan.backend.todo_list_spring.todo.domain.vo.OwnerId;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TodoDomainRepositoryAdapter implements TodoRepository {

    private final TodoRepositorySpringData todoRepositorySpringData;

    @Override
    public void save(Todo todo) {
        TodoEntity entity = TodoEntity.fromDomain(todo);
        todoRepositorySpringData.save(entity)
                .subscribeOn(Schedulers.boundedElastic())
                .block();
    }

    @Override
    public Todo findById(TodoId id) {
        Long numericId = Long.parseLong(id.getValue().substring(0, 8), 16);
        return todoRepositorySpringData.findById(numericId)
                .map(TodoEntity::toDomain)
                .subscribeOn(Schedulers.boundedElastic())
                .block();
    }

    @Override
    public List<Todo> findAllByOwner(OwnerId ownerId) {
        return todoRepositorySpringData.findAllByOwnerId(ownerId.getValue())
                .map(TodoEntity::toDomain)
                .collectList()
                .subscribeOn(Schedulers.boundedElastic())
                .block();
    }

    @Override
    public int countActiveByOwner(OwnerId ownerId) {
        return todoRepositorySpringData.countActiveByOwnerId(ownerId.getValue())
                .subscribeOn(Schedulers.boundedElastic())
                .block()
                .intValue();
    }

    @Override
    public List<Todo> findAllOverdue() {
        return todoRepositorySpringData.findAllOverdue()
                .map(TodoEntity::toDomain)
                .collectList()
                .subscribeOn(Schedulers.boundedElastic())
                .block();
    }

    @Override
    public void delete(TodoId id) {
        Long numericId = Long.parseLong(id.getValue().substring(0, 8), 16);
        todoRepositorySpringData.deleteById(numericId)
                .subscribeOn(Schedulers.boundedElastic())
                .block();
    }
}
