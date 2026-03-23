package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.GetTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@AllArgsConstructor
@Service
public class GetTodo implements GetTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    @Override
    public Mono<Todo> getTodo(Long id) {
        return todoRepositoryPort.findById(id)
                .switchIfEmpty(
                        Mono.error(BusinessException.getInstance("Entity not found", 404))
                );
    }
}
