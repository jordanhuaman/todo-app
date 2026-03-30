package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jordan.backend.todo_list_spring.todo.application.ports.output.TodoReadRepository;
import jordan.backend.todo_list_spring.todo.domain.dto.out.AssigneeDto;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoDetailDto;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoSummaryDto;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoReadModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Slf4j
public class TodoReadRepositoryAdapter implements TodoReadRepository {

    private final TodoProjectionRepository projectionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<TodoDetailDto> findDetailById(String todoId) {
        UUID todoUuid = UUID.fromString(todoId);
        
        return projectionRepository.findAll()
            .filter(rm -> rm.getTodoId().equals(todoUuid))
            .next()
            .map(this::toDetailDto);
    }

    @Override
    public Flux<TodoSummaryDto> findAllByOwner(String ownerId) {
        UUID ownerUuid = UUID.fromString(ownerId);
        
        return projectionRepository.findByOwnerId(ownerUuid)
            .map(this::toSummaryDto);
    }

    @Override
    public Flux<TodoSummaryDto> findAll() {
        return projectionRepository.findAll()
            .map(this::toSummaryDto);
    }

    private TodoDetailDto toDetailDto(TodoReadModel rm) {
        List<AssigneeDto> assignees = parseAssignees(rm.getAssigneesJson());
        List<String> blockedBy = parseBlockedBy(rm.getBlockedByJson());
        
        return new TodoDetailDto(
            rm.getTodoId().toString(),
            rm.getOwnerId().toString(),
            rm.getOwnerName(),
            rm.getTitle(),
            rm.getStatus(),
            rm.getPriority(),
            rm.getDueDate() != null ? rm.getDueDate().atZone(ZoneOffset.UTC).toLocalDate().toString() : null,
            assignees,
            blockedBy,
            rm.getCreatedAt() != null ? rm.getCreatedAt().toString() : null,
            rm.getUpdatedAt() != null ? rm.getUpdatedAt().toString() : null
        );
    }

    private TodoSummaryDto toSummaryDto(TodoReadModel rm) {
        return new TodoSummaryDto(
            rm.getTodoId().toString(),
            rm.getTitle(),
            rm.getStatus(),
            rm.getPriority(),
            rm.getDueDate() != null ? rm.getDueDate().atZone(ZoneOffset.UTC).toLocalDate().toString() : null,
            rm.getOwnerId().toString(),
            rm.getOwnerName()
        );
    }

    private List<AssigneeDto> parseAssignees(String json) {
        if (json == null || json.isEmpty() || json.equals("[]")) {
            return List.of();
        }
        try {
            List<Map<String, String>> list = objectMapper.readValue(json, new TypeReference<List<Map<String, String>>>() {});
            return list.stream()
                .map(m -> new AssigneeDto(
                    m.get("userId"),
                    "User-" + m.get("userId").substring(0, 8),
                    null,
                    m.get("role")
                ))
                .toList();
        } catch (Exception e) {
            log.error("Error parsing assignees", e);
            return List.of();
        }
    }

    private List<String> parseBlockedBy(String json) {
        if (json == null || json.isEmpty() || json.equals("[]")) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.error("Error parsing blockedBy", e);
            return List.of();
        }
    }
}
