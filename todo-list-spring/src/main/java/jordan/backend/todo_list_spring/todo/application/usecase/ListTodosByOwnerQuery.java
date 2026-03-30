package jordan.backend.todo_list_spring.todo.application.usecase;

import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoSummaryDto;
import reactor.core.publisher.Flux;

public interface ListTodosByOwnerQuery {
    Flux<TodoSummaryDto> execute(String ownerId);
}
