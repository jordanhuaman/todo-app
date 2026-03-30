package jordan.backend.todo_list_spring.todo.framework.output.projection;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jordan.backend.todo_list_spring.todo.domain.event.*;
import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.TodoProjectionRepository;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.TodoReadModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TodoProjectionHandler {

    private final TodoProjectionRepository projectionRepository;
    private final ObjectMapper objectMapper;

    public void handle(DomainEvent event) {
        if (event instanceof TodoCreatedEvent e) {
            handleTodoCreated(e);
        } else if (event instanceof TodoAssignedEvent e) {
            handleTodoAssigned(e);
        } else if (event instanceof TodoCompletedEvent e) {
            handleTodoCompleted(e);
        } else if (event instanceof TodoStatusChangedEvent e) {
            handleTodoStatusChanged(e);
        } else if (event instanceof TodoPriorityEscalatedEvent e) {
            handleTodoPriorityEscalated(e);
        }
    }

    private void handleTodoCreated(TodoCreatedEvent event) {
        TodoReadModel readModel = new TodoReadModel(
            UUID.fromString(event.getAggregateId()),
            UUID.fromString(event.getOwnerId()),
            getOwnerName(event.getOwnerId()),
            event.getTitle(),
            "BACKLOG",
            event.getPriority().name(),
            event.getDueDate() != null ? event.getDueDate().atStartOfDay().toInstant(java.time.ZoneOffset.UTC) : null
        );
        projectionRepository.save(readModel).block();
        log.info("Projection created for todo: {}", event.getAggregateId());
    }

    private void handleTodoAssigned(TodoAssignedEvent event) {
        UUID todoId = UUID.fromString(event.getAggregateId());
        
        projectionRepository.findAll()
            .filter(rm -> rm.getTodoId().equals(todoId))
            .flatMap(rm -> {
                try {
                    List<Map<String, String>> assignees = objectMapper.readValue(
                        rm.getAssigneesJson(), 
                        new TypeReference<List<Map<String, String>>>() {}
                    );
                    
                    assignees.add(Map.of(
                        "userId", event.getUserId(),
                        "role", event.getRole().name()
                    ));
                    
                    rm.updateAssignees(objectMapper.writeValueAsString(assignees));
                    return projectionRepository.save(rm);
                } catch (Exception e) {
                    log.error("Error updating assignees", e);
                    return reactor.core.publisher.Mono.empty();
                }
            })
            .blockLast();
        
        log.info("Projection updated for assignment: {}", event.getAggregateId());
    }

    private void handleTodoCompleted(TodoCompletedEvent event) {
        UUID todoId = UUID.fromString(event.getAggregateId());
        
        projectionRepository.findAll()
            .filter(rm -> rm.getTodoId().equals(todoId))
            .flatMap(rm -> {
                rm.updateStatus("DONE");
                return projectionRepository.save(rm);
            })
            .blockLast();
        
        log.info("Projection updated to DONE: {}", event.getAggregateId());
    }

    private void handleTodoStatusChanged(TodoStatusChangedEvent event) {
        UUID todoId = UUID.fromString(event.getAggregateId());
        
        projectionRepository.findAll()
            .filter(rm -> rm.getTodoId().equals(todoId))
            .flatMap(rm -> {
                rm.updateStatus(event.getTo().name());
                return projectionRepository.save(rm);
            })
            .blockLast();
        
        log.info("Projection status changed: {} -> {}", event.getFrom(), event.getTo());
    }

    private void handleTodoPriorityEscalated(TodoPriorityEscalatedEvent event) {
        UUID todoId = UUID.fromString(event.getAggregateId());
        
        projectionRepository.findAll()
            .filter(rm -> rm.getTodoId().equals(todoId))
            .flatMap(rm -> {
                rm.updatePriority(event.getNewPriority().name());
                return projectionRepository.save(rm);
            })
            .blockLast();
        
        log.info("Projection priority escalated: {} -> {}", event.getOldPriority(), event.getNewPriority());
    }

    private String getOwnerName(String ownerId) {
        return "User-" + ownerId.substring(0, 8);
    }
}
