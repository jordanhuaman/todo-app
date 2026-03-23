package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.UpdateTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@AllArgsConstructor
@Service
public class UpdateTodo implements UpdateTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    @Override
    public Mono<String> updateTodo(Long id, String title) {
        return todoRepositoryPort.findById(id)
                .switchIfEmpty(
                        Mono.error(BusinessException.getInstance("Entity not found", 404))
                )
                .flatMap(entity -> todoRepositoryPort.update(entity.getId(), title))
                .then(Mono.fromSupplier(() -> {
                    return "Todo updated successfully";
                }));
    }
}
