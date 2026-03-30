package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.EventStore;
import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.CompleteTodoCommand;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.service.TodoDomainService;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompleteTodoCommandHandler implements CompleteTodoCommand {

    private final TodoRepositoryPort repositoryPort;
    private final EventStore eventStore;
    private final TodoDomainService domainService;

    @Override
    public void execute(String todoId) {
        TodoId id = TodoId.of(todoId);
        Todo todo = eventStore.load(id);
        
        if (todo == null) {
            throw new RuntimeException("Todo not found");
        }

        domainService.completeTodo(todo);
        
        repositoryPort.save(todo);
        eventStore.save(todo, todo.pullDomainEvents());
    }
}
