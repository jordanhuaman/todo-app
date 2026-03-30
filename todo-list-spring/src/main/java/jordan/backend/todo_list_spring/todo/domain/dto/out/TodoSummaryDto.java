package jordan.backend.todo_list_spring.todo.domain.dto.out;

public record TodoSummaryDto(
    String id,
    String title,
    String status,
    String priority,
    String dueDate,
    String ownerId,
    String ownerName
) {}
