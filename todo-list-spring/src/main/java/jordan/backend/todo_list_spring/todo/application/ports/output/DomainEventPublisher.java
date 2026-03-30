package jordan.backend.todo_list_spring.todo.application.ports.output;

import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;

import java.util.List;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
    void publishAll(List<DomainEvent> events);
}
