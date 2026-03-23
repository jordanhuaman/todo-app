package jordan.backend.todo_list_spring.todo.domain.dto.in;

import org.springframework.http.codec.multipart.FilePart;

public record FormFile(String name, FilePart file) {
}
