package jordan.backend.todo_list_spring.todo.framework.input.rest;

import jordan.backend.todo_list_spring.todo.application.ports.input.AssignUserCommandHandler;
import jordan.backend.todo_list_spring.todo.application.ports.input.CompleteTodoCommandHandler;
import jordan.backend.todo_list_spring.todo.application.ports.input.CreateTodo;
import jordan.backend.todo_list_spring.todo.application.ports.input.GetTodoByQueryHandler;
import jordan.backend.todo_list_spring.todo.application.ports.input.ListTodosByOwnerQueryHandler;
import jordan.backend.todo_list_spring.todo.application.usecase.DeleteTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.dto.in.*;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoDetailDto;
import jordan.backend.todo_list_spring.todo.domain.dto.out.TodoSummaryDto;
import jordan.backend.todo_list_spring.todo.framework.output.s3.FilePartAdapter;
import jordan.backend.todo_list_spring.todo.application.ports.output.S3StoragePort;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/todos")
@AllArgsConstructor
public class TodoRestAdapter {

    private final CreateTodo createTodo;
    private final GetTodoByQueryHandler getTodoByQueryHandler;
    private final ListTodosByOwnerQueryHandler listTodosByOwnerQueryHandler;
    private final DeleteTodoUseCase deleteTodoUseCase;
    private final AssignUserCommandHandler assignUserCommandHandler;
    private final CompleteTodoCommandHandler completeTodoCommandHandler;
    private final S3StoragePort s3StoragePort;
    private final FilePartAdapter filePartAdapter;

    @GetMapping("/health")
    public Mono<String> healthcheck() {
        return Mono.just("OK");
    }

    @PostMapping("")
    public Mono<ResponseEntity<CreateTodoResponse>> createTodo(
            @RequestBody CreateTodoRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        
        return createTodo.execute(new CreateTodoCommand(
            null,
            userId != null ? userId : request.ownerId(),
            request.title(),
            request.priority(),
            request.dueDate()
        )).map(id -> ResponseEntity.status(HttpStatus.CREATED)
            .body(new CreateTodoResponse(id, "Todo created successfully")));
    }

    @GetMapping("")
    public Flux<TodoSummaryDto> getAllTodos(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        
        if (userId != null) {
            return listTodosByOwnerQueryHandler.execute(userId);
        }
        return Flux.empty();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<TodoDetailDto>> getTodo(
            @PathVariable String id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        
        return getTodoByQueryHandler.execute(id, userId != null ? userId : "")
            .map(ResponseEntity::ok)
            .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/assign")
    public Mono<ResponseEntity<Void>> assignUser(
            @PathVariable String id,
            @RequestBody AssignUserRequest request) {
        
        assignUserCommandHandler.execute(id, request.userId(), request.role());
        return Mono.just(ResponseEntity.ok().<Void>build());
    }

    @PostMapping("/{id}/complete")
    public Mono<ResponseEntity<Void>> completeTodo(@PathVariable String id) {
        
        completeTodoCommandHandler.execute(id);
        return Mono.just(ResponseEntity.ok().<Void>build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteTodo(@PathVariable String id) {
        
        return deleteTodoUseCase.deleteTodo(id)
            .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    @PostMapping("/upload")
    public Mono<String> upload(FilePart file) {
        S3StoragePort.FileWrapper fileWrapper = filePartAdapter.toFileWrapper(file);
        return s3StoragePort.uploadFile(fileWrapper)
            .thenReturn("File uploaded successfully!");
    }

    public record CreateTodoResponse(String id, String message) {}
}
