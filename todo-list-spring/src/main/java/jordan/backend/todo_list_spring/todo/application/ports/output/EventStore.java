package jordan.backend.todo_list_spring.todo.application.ports.output;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;

import java.util.List;

public interface EventStore {
    void save(Todo aggregate, List<DomainEvent> events);
    Todo load(TodoId id);
}
