package jordan.backend.todo_list_spring.todo.application.usecase;

import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoDetailDto;
import reactor.core.publisher.Mono;

public interface GetTodoByQuery {
    Mono<TodoDetailDto> execute(String todoId, String requesterId);
}
