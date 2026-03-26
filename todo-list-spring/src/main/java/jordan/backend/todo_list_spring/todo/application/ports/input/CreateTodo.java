package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.CreateTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
@Slf4j
public class CreateTodo implements CreateTodoUseCase {

    private final TodoRepositoryPort repositoryPort;


    @Override
    public Mono<String> createTodo(String title, String ownerId) {
        log.info("Creating todo with title: {}, ownerId: {}", title, ownerId);
        Todo todo = Todo.getInstance();
        log.debug("Before entity creation");
        todo.createTodo(todo, title, ownerId);
        log.debug("After entity creation, todo: {}", todo);
        return repositoryPort.save(todo)
                .doOnSuccess(saved -> log.info("Todo saved successfully with id: {}", saved.getId()))
                .doOnError(error -> log.error("Error saving todo: {}", error.getMessage(), error))
                .map(saved -> saved.getId().toString());
    }
}
