package jordan.backend.todo_list_spring.todo.application.ports.output;

import reactor.core.publisher.Mono;

public interface S3StoragePort {
    Mono<Void> uploadFile(FileWrapper file);
    
    interface FileWrapper {
        String filename();
        byte[] content();
    }
}
