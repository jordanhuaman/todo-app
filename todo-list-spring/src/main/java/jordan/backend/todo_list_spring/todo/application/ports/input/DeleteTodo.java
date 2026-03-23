package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.DeleteTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@AllArgsConstructor
@Service
public class DeleteTodo implements DeleteTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    @Override
    public Mono<Long> deleteTodo(Long id) {
        return todoRepositoryPort.findById(id)
                .switchIfEmpty(
                        Mono.error(BusinessException.getInstance("Entity not found", 404))
                )
                .flatMap(entity -> todoRepositoryPort.deleteById(id))
                .map(unused -> id);
    }
}
