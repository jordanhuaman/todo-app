package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jordan.backend.todo_list_spring.todo.application.ports.output.EventStore;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.event.*;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.DomainEventEntity;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.OutboxEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventStoreAdapter implements EventStore {

    private static final Map<String, String> TOPIC_MAP = Map.of(
        "todo.created", "tasks.events.v1",
        "todo.assigned", "tasks.events.v1",
        "todo.completed", "tasks.events.v1",
        "todo.status_changed", "tasks.events.v1",
        "todo.priority_escalated", "tasks.events.v1"
    );

    private final DomainEventRepository eventRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void save(Todo aggregate, List<DomainEvent> events) {
        if (events.isEmpty()) {
            return;
        }

        UUID aggregateId = UUID.fromString(aggregate.getId().getValue());
        int baseVersion = aggregate.getVersion();

        List<DomainEventEntity> eventEntities = new java.util.ArrayList<>();
        List<OutboxEntity> outboxEntities = new java.util.ArrayList<>();

        for (int i = 0; i < events.size(); i++) {
            DomainEvent event = events.get(i);
            try {
                Map<String, Object> eventPayload = getPayload(event);
                String payloadJson = objectMapper.writeValueAsString(buildOutboxMessage(event, eventPayload));
                
                DomainEventEntity eventEntity = new DomainEventEntity(
                    aggregateId,
                    event.getEventType(),
                    objectMapper.writeValueAsString(eventPayload),
                    baseVersion + i + 1,
                    event.getOccurredOn()
                );
                eventEntities.add(eventEntity);

                String topic = TOPIC_MAP.getOrDefault(event.getEventType(), "tasks.events.v1");
                OutboxEntity outboxEntity = new OutboxEntity(
                    event.getEventType(),
                    topic,
                    payloadJson
                );
                outboxEntities.add(outboxEntity);

            } catch (JsonProcessingException e) {
                throw new BusinessException("Failed to serialize event: " + e.getMessage(), 500);
            }
        }

        eventRepository.saveAll(eventEntities);
        outboxRepository.saveAll(outboxEntities);
        log.info("Saved {} events and outbox entries for aggregate {}", events.size(), aggregateId);
    }

    private Map<String, Object> buildOutboxMessage(DomainEvent event, Map<String, Object> payload) {
        Map<String, Object> message = new HashMap<>();
        message.put("eventId", UUID.randomUUID().toString());
        message.put("eventType", event.getEventType());
        message.put("occurredOn", event.getOccurredOn().toString());
        message.put("aggregateId", event.getAggregateId());
        message.put("source", "task-service");
        message.put("payload", payload);
        return message;
    }

    @Override
    public Todo load(TodoId id) {
        UUID aggregateId = UUID.fromString(id.getValue());
        
        List<DomainEvent> events = eventRepository.findByAggregateIdOrderByVersionAsc(aggregateId)
                .map(this::deserializeEvent)
                .collectList()
                .block();

        if (events == null || events.isEmpty()) {
            return null;
        }

        return Todo.reconstitute(events);
    }
    @Override
    public Mono<Todo> load(TodoId id) {
        UUID aggregateId = UUID.fromString(id.getValue());

        return eventRepository.findByAggregateIdOrderByVersionAsc(aggregateId)
                .map(this::deserializeEvent)
                .collectList()
                .filter(events -> !events.isEmpty())
                .map(Todo::reconstitute);
    }

    private Map<String, Object> getPayload(DomainEvent event) {
        Map<String, Object> payload = new HashMap<>();
        
        if (event instanceof TodoCreatedEvent e) {
            payload.put("todoId", e.getAggregateId());
            payload.put("ownerId", e.getOwnerId());
            payload.put("title", e.getTitle());
            payload.put("priority", e.getPriority().name());
            payload.put("dueDate", e.getDueDate() != null ? e.getDueDate().toString() : null);
        } else if (event instanceof TodoAssignedEvent e) {
            payload.put("todoId", e.getAggregateId());
            payload.put("userId", e.getUserId());
            payload.put("role", e.getRole().name());
            payload.put("assignedAt", e.getAssignedAt().toString());
        } else if (event instanceof TodoCompletedEvent e) {
            payload.put("todoId", e.getAggregateId());
            payload.put("ownerId", e.getOwnerId());
            payload.put("completedAt", e.getCompletedAt().toString());
        } else if (event instanceof TodoStatusChangedEvent e) {
            payload.put("todoId", e.getAggregateId());
            payload.put("from", e.getFrom().name());
            payload.put("to", e.getTo().name());
        } else if (event instanceof TodoPriorityEscalatedEvent e) {
            payload.put("todoId", e.getAggregateId());
            payload.put("oldPriority", e.getOldPriority().name());
            payload.put("newPriority", e.getNewPriority().name());
        }
        
        return payload;
    }

    @SuppressWarnings("unchecked")
    private DomainEvent deserializeEvent(DomainEventEntity entity) {
        try {
            Map<String, Object> payload = objectMapper.readValue(entity.getPayload(), Map.class);
            
            return switch (entity.getEventType()) {
                case "todo.created" -> new TodoCreatedEvent(
                    (String) payload.get("todoId"),
                    (String) payload.get("ownerId"),
                    (String) payload.get("title"),
                    jordan.backend.todo_list_spring.todo.domain.vo.Priority.valueOf((String) payload.get("priority")),
                    payload.get("dueDate") != null ? java.time.LocalDate.parse((String) payload.get("dueDate")) : null
                );
                case "todo.assigned" -> new TodoAssignedEvent(
                    (String) payload.get("todoId"),
                    (String) payload.get("userId"),
                    jordan.backend.todo_list_spring.todo.domain.entity.AssignmentRole.valueOf((String) payload.get("role")),
                    java.time.Instant.parse((String) payload.get("assignedAt"))
                );
                case "todo.completed" -> new TodoCompletedEvent(
                    (String) payload.get("todoId"),
                    (String) payload.get("ownerId"),
                    java.time.Instant.parse((String) payload.get("completedAt"))
                );
                case "todo.status_changed" -> new TodoStatusChangedEvent(
                    (String) payload.get("todoId"),
                    jordan.backend.todo_list_spring.todo.domain.entity.State.valueOf((String) payload.get("from")),
                    jordan.backend.todo_list_spring.todo.domain.entity.State.valueOf((String) payload.get("to"))
                );
                case "todo.priority_escalated" -> new TodoPriorityEscalatedEvent(
                    (String) payload.get("todoId"),
                    jordan.backend.todo_list_spring.todo.domain.vo.Priority.valueOf((String) payload.get("oldPriority")),
                    jordan.backend.todo_list_spring.todo.domain.vo.Priority.valueOf((String) payload.get("newPriority"))
                );
                default -> throw new BusinessException("Unknown event type: " + entity.getEventType(), 500);
            };
        } catch (JsonProcessingException e) {
            throw new BusinessException("Failed to deserialize event: " + e.getMessage(), 500);
        }
    }
}
