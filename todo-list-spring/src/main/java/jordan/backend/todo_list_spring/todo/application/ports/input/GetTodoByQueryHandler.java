package jordan.backend.todo_list_spring.todo.application.ports.input;

import jordan.backend.todo_list_spring.todo.application.ports.output.TodoReadRepository;
import jordan.backend.todo_list_spring.todo.application.usecase.GetTodoByQuery;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoDetailDto;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
public class GetTodoByQueryHandler implements GetTodoByQuery {

    private final TodoReadRepository readRepository;

    @Override
    public Mono<TodoDetailDto> execute(String todoId, String requesterId) {
        return readRepository.findDetailById(todoId)
                .switchIfEmpty(Mono.error(new BusinessException("Todo not found", 404)))
                .flatMap(dto -> {
                    boolean isAuthorized = dto.ownerId().equals(requesterId) ||
                            dto.assignees().stream().anyMatch(a -> a.userId().equals(requesterId));
                    
                    if (!isAuthorized) {
                        return Mono.error(new BusinessException("Access denied", 403));
                    }
                    return Mono.just(dto);
                });
    }
}
