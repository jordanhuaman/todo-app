package jordan.backend.todo_list_spring.todo.framework.output.postgres;

import jordan.backend.todo_list_spring.todo.application.ports.output.DomainEventPublisher;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.vo.TodoId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DomainEventPublisherAdapter implements DomainEventPublisher {

    private final EventStoreAdapter eventStoreAdapter;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing event: {}", event.getEventType());
    }

    @Override
    public void publishAll(List<DomainEvent> events) {
        log.debug("Publishing {} events", events.size());
    }
}
