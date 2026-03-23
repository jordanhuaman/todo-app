package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoEntity;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class TodoRepositoryAdapter implements TodoRepositoryPort {

    private final TodoRepository todoRepository;

    public TodoRepositoryAdapter(TodoRepository repository){
        this.todoRepository = repository;
    }

    @Override
    public Flux<Todo> findAll() {
        return todoRepository.findAll()
                .map(TodoEntity::toDomain);
    }

    @Override
    public Mono<Todo> findById(Long id) {
        return todoRepository.findById(id)
                .map(TodoEntity::toDomain);
    }

    @Override
    public Mono<Todo> save(Todo todo) {
        TodoEntity entity = TodoEntity.fromDomain(todo);
        return todoRepository.save(entity)
                .map(TodoEntity::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return todoRepository.deleteById(id);
    }

    @Override
    public Mono<Void> update(Long id, String title) {
        return todoRepository.updateTodo(id, title);
    }
}
