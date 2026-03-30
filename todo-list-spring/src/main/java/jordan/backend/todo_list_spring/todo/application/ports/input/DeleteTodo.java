package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.DeleteTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@AllArgsConstructor
@Service
public class DeleteTodo implements DeleteTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    @Override
    public Mono<String> deleteTodo(String id) {
        TodoId todoId = TodoId.of(id);
        return todoRepositoryPort.findById(todoId)
                .switchIfEmpty(
                        Mono.error(new BusinessException("Todo not found", 404))
                )
                .flatMap(entity -> todoRepositoryPort.deleteById(entity.getId()))
                .then(Mono.just(id));
    }
}
