package jordan.backend.todo_list_spring.todo.domain.repository;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.vo.OwnerId;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;

import java.util.List;

public interface TodoRepository {
    void save(Todo todo);
    Todo findById(TodoId id);
    List<Todo> findAllByOwner(OwnerId ownerId);
    int countActiveByOwner(OwnerId ownerId);
    List<Todo> findAllOverdue();
    void delete(TodoId id);
}
