package jordan.backend.todo_list_spring.todo.domain.dto.out;

import java.util.List;

public record TodoDetailDto(
    String id,
    String ownerId,
    String ownerName,
    String title,
    String status,
    String priority,
    String dueDate,
    List<AssigneeDto> assignees,
    List<String> blockedBy,
    String createdAt,
    String updatedAt
) {}
