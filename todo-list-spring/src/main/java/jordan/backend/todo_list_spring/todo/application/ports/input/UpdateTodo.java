package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.UpdateTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@AllArgsConstructor
@Service
public class UpdateTodo implements UpdateTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    @Override
    public Mono<String> updateTodo(String id, String title) {
        TodoId todoId = TodoId.of(id);
        return todoRepositoryPort.findById(todoId)
                .switchIfEmpty(
                        Mono.error(new BusinessException("Todo not found", 404))
                )
                .flatMap(entity -> todoRepositoryPort.update(entity.getId(), title))
                .then(Mono.just("Todo updated successfully"));
    }
}
