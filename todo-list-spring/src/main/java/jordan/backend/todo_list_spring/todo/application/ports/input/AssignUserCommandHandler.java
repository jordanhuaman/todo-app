package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.EventStore;
import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.application.usecase.AssignUserCommand;
import jordan.backend.todo_list_spring.todo.domain.entity.AssignmentRole;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssignUserCommandHandler implements AssignUserCommand {

    private final TodoRepositoryPort repositoryPort;
    private final EventStore eventStore;

    @Override
    public void execute(String todoId, String userId, String role) {
        TodoId id = TodoId.of(todoId);
        Todo todo = eventStore.load(id);
        
        if (todo == null) {
            throw new RuntimeException("Todo not found");
        }

        AssignmentRole assignmentRole = role != null 
            ? AssignmentRole.valueOf(role.toUpperCase()) 
            : AssignmentRole.ASSIGNEE;

        todo.assignUser(userId, assignmentRole);
        
        repositoryPort.save(todo);
        eventStore.save(todo, todo.pullDomainEvents());
    }
}
