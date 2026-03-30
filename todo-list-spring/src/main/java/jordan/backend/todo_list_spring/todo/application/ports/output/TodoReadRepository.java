package jordan.backend.todo_list_spring.todo.application.ports.output;

import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoDetailDto;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoSummaryDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TodoReadRepository {
    Mono<TodoDetailDto> findDetailById(String todoId);
    Flux<TodoSummaryDto> findAllByOwner(String ownerId);
    Flux<TodoSummaryDto> findAll();
}
