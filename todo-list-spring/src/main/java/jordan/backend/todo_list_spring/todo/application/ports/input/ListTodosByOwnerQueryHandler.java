package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoReadRepository;
import jordan.backend.todo_list_spring.todo.application.usecase.ListTodosByOwnerQuery;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoSummaryDto;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@AllArgsConstructor
public class ListTodosByOwnerQueryHandler implements ListTodosByOwnerQuery {

    private final TodoReadRepository readRepository;

    @Override
    public Flux<TodoSummaryDto> execute(String ownerId) {
        return readRepository.findAllByOwner(ownerId);
    }
}
