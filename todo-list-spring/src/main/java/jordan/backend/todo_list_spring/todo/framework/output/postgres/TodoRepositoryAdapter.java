package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@Slf4j
public class TodoRepositoryAdapter implements TodoRepositoryPort {

    private final TodoRepositorySpringData todoRepositorySpringData;

    public TodoRepositoryAdapter(TodoRepositorySpringData todoRepositorySpringData){
        this.todoRepositorySpringData = todoRepositorySpringData;
    }

    @Override
    public Flux<Todo> findAll() {
        return todoRepositorySpringData.findAll()
                .doOnNext(entity -> log.debug("Found entity: {}", entity))
                .map(TodoEntity::toDomain);
    }

    @Override
    public Mono<Todo> findById(TodoId id) {
        log.debug("Finding todo by id: {}", id);
        Long numericId = Long.parseLong(id.getValue().substring(0, 8), 16);
        return todoRepositorySpringData.findById(numericId)
                .doOnNext(entity -> log.debug("Found entity: {}", entity))
                .map(TodoEntity::toDomain);
    }

    @Override
    public Mono<Todo> save(Todo todo) {
        log.info("Saving todo: {}", todo);
        TodoEntity entity = TodoEntity.fromDomain(todo);
        log.debug("Entity created: {}", entity);
        return todoRepositorySpringData.save(entity)
                .doOnSuccess(saved -> log.info("Entity saved successfully: {}", saved))
                .doOnError(error -> log.error("Error saving entity: {}", error.getMessage(), error))
                .map(TodoEntity::toDomain);
    }

    @Override
    public Mono<Void> deleteById(TodoId id) {
        Long numericId = Long.parseLong(id.getValue().substring(0, 8), 16);
        return todoRepositorySpringData.deleteById(numericId);
    }

    @Override
    public Mono<Void> update(TodoId id, String title) {
        Long numericId = Long.parseLong(id.getValue().substring(0, 8), 16);
        return todoRepositorySpringData.updateTodo(numericId, title);
    }
}
