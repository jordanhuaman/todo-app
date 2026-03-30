package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.DomainEventPublisher;
import jordan.backend.todo_list_spring.todo.application.ports.output.TodoRepositoryPort;
import jordan.backend.todo_list_spring.todo.domain.dto.in.CreateTodoCommand;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.service.TodoDomainService;
import jordan.backend.todo_list_spring.todo.domain.vo.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class CreateTodo {

    private final TodoRepositoryPort repositoryPort;
    private final TodoDomainService domainService;
    private final DomainEventPublisher eventPublisher;

    public Mono<String> execute(CreateTodoCommand command) {
        log.info("Creating todo with title: {}, ownerId: {}", command.title(), command.ownerId());

        return Mono.fromCallable(() -> {
            OwnerId ownerId = OwnerId.of(command.ownerId());
            Title title = Title.of(command.title());
            Priority priority = command.priority() != null 
                ? Priority.fromString(command.priority()) 
                : Priority.MEDIUM;
            DueDate dueDate = command.dueDate() != null 
                ? DueDate.of(command.dueDate()) 
                : null;

            Todo todo = domainService.createTodo(ownerId, title, priority, dueDate);
            repositoryPort.save(todo);

            eventPublisher.publishAll(todo.pullDomainEvents());

            log.info("Todo created successfully with id: {}", todo.getId().getValue());
            return command.requestId() != null ? command.requestId() : UUID.randomUUID().toString();
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
