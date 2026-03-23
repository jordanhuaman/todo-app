package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.FindAllTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@AllArgsConstructor
@Service
public class FindAll implements FindAllTodoUseCase {
    private final TodoRepositoryPort repositoryPort;


    @Override
    public Flux<Todo> findAll() {
        return repositoryPort.findAll();
    }
}
