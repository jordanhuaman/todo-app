package jordan.backend.todo_list_spring.todo.domain.entity;

import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import jordan.backend.todo_list_spring.todo.domain.vo.OwnerId;

import java.time.Instant;
import java.util.UUID;

public final class Todo_Assignments {
    private Long id;
    private OwnerId userId;
    private TodoId todoId;
    private AssignmentRole role;
    private Instant createdAt;
    private Instant updatedAt;
    private Todo todo;

    public Todo_Assignments() {
    }

    public static Todo_Assignments create(TodoId todoId, String userId, AssignmentRole role) {
        Todo_Assignments assignment = new Todo_Assignments();
        assignment.todoId = todoId;
        assignment.userId = OwnerId.of(userId);
        assignment.role = role;
        assignment.createdAt = Instant.now();
        assignment.updatedAt = Instant.now();
        return assignment;
    }

    public static Todo_Assignments of(String rawUseId, String rawTodoId, Todo todo){
        Todo_Assignments entity = new Todo_Assignments();
        OwnerId ownerId = OwnerId.of(rawUseId);
        TodoId todoId = TodoId.of(rawTodoId);
        AssignmentRole role = AssignmentRole.OWNER;


        entity.setUserId(ownerId);
        entity.setTodoId(todoId);
        entity.setRole(role);
        entity.setCreatedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());
        entity.setTodo(todo);


        return entity;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OwnerId getUserId() {
        return userId;
    }

    public void setUserId(OwnerId userId) {
        this.userId = userId;
    }

    public TodoId getTodoId() {
        return todoId;
    }

    public void setTodoId(TodoId todoId) {
        this.todoId = todoId;
    }

    public AssignmentRole getRole() {
        return role;
    }

    public void setRole(AssignmentRole role) {
        this.role = role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Todo getTodo() {
        return todo;
    }

    public void setTodo(Todo todo) {
        this.todo = todo;
    }
}
