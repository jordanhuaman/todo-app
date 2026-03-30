package jordan.backend.todo_list_spring.todo.domain.dto.out;

public record AssigneeDto(
    String userId,
    String name,
    String avatar,
    String role
) {}
