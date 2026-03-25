package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.CreateTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
public class CreateTodo implements CreateTodoUseCase {

    private final TodoRepositoryPort repositoryPort;


    @Override
    public Mono<String> createTodo(String title) {
        Todo todo = Todo.getInstance();
        todo.createTodo(todo, title);
        return repositoryPort.save(todo)
                .map(saved -> saved.getId().toString());
    }
}
