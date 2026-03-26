package jordan.backend.todo_list_spring.todo.framework.input.rest;

import jordan.backend.todo_list_spring.todo.application.ports.output.S3StoragePort;
import jordan.backend.todo_list_spring.todo.application.usecase.CreateTodoUseCase;
import jordan.backend.todo_list_spring.todo.application.usecase.FindAllTodoUseCase;
import jordan.backend.todo_list_spring.todo.application.usecase.GetTodoUseCase;
import jordan.backend.todo_list_spring.todo.application.usecase.UpdateTodoUseCase;
import jordan.backend.todo_list_spring.todo.domain.dto.in.CreateTodoRequest;
import jordan.backend.todo_list_spring.todo.domain.dto.in.FormFile;
import jordan.backend.todo_list_spring.todo.domain.dto.in.UpdateTodoRequest;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.framework.output.s3.FilePartAdapter;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/todos")
@AllArgsConstructor
public class TodoRestAdapter {

    private final FindAllTodoUseCase findAllTodoUseCase;
    private final CreateTodoUseCase createTodoUseCase;
    private final GetTodoUseCase getTodoUseCase;
    private final UpdateTodoUseCase updateTodoUseCase;
    private final S3StoragePort s3StoragePort;
    private final FilePartAdapter filePartAdapter;

    @GetMapping("/health")
    public Mono<String> healthcheck() {return Mono.just("Hello");}
    @PostMapping("")
    public Mono<String> createTodo(@RequestBody CreateTodoRequest todo){return createTodoUseCase.createTodo(todo.title(), todo.ownerId());}
    @GetMapping("")
    public Flux<Todo> getAllTodo() {
        return this.findAllTodoUseCase.findAll();
    }
    @GetMapping("/{id}")
    public Mono<Todo> getTodo(@PathVariable Long id){ return this.getTodoUseCase.getTodo(id);}
    @PutMapping(value = "/{id}",consumes = "application/json")
    public Mono<String> updateTodo(@PathVariable Long id, @RequestBody UpdateTodoRequest request){ return this.updateTodoUseCase.updateTodo(id, request.title());}

    @PostMapping("/upload")
    public Mono<String> upload(FilePart file){
        S3StoragePort.FileWrapper fileWrapper = filePartAdapter.toFileWrapper(file);
        return s3StoragePort.uploadFile(fileWrapper)
                .thenReturn("File uploaded successfully!");
    }
}
