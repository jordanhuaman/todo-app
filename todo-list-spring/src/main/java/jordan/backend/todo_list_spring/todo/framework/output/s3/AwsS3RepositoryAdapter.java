package jordan.backend.todo_list_spring.todo.framework.output.s3;

import jordan.backend.todo_list_spring.todo.application.ports.output.S3StoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class AwsS3RepositoryAdapter implements S3StoragePort {

    private final S3Client s3Client;
    private final String bucketName;

    public AwsS3RepositoryAdapter(S3Client s3Client, @Value("${aws.bucket.name}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    @Override
    public Mono<Void> uploadFile(FileWrapper file) {
        return Mono.fromRunnable(() -> {
            s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(file.filename())
                        .build(),
                RequestBody.fromBytes(file.content())
            );
        });
    }
}
