package jordan.backend.todo_list_spring.todo.framework.output.s3;

import jordan.backend.todo_list_spring.todo.application.ports.output.S3StoragePort;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

@Component
public class FilePartAdapter {

    public S3StoragePort.FileWrapper toFileWrapper(FilePart filePart) {
        byte[] content = filePart.content()
                .map(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    return bytes;
                })
                .reduce(new byte[0], (a, b) -> {
                    byte[] result = new byte[a.length + b.length];
                    System.arraycopy(a, 0, result, 0, a.length);
                    System.arraycopy(b, 0, result, a.length, b.length);
                    return result;
                })
                .block();

        return new S3StoragePort.FileWrapper() {
            @Override
            public String filename() {
                return filePart.filename();
            }

            @Override
            public byte[] content() {
                return content != null ? content : new byte[0];
            }
        };
    }
}
