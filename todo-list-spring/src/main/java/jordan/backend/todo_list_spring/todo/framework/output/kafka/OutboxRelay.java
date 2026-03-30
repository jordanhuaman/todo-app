package jordan.backend.todo_list_spring.todo.framework.output.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.OutboxRepository;
import jordan.backend.todo_list_spring.todo.framework.output.postgres.entity.OutboxEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxRelay implements CommandLineRunner {

    private final OutboxRepository outboxRepository;
    private final KafkaEventPublisher kafkaPublisher;
    private final ObjectMapper objectMapper;

    private volatile boolean running = true;

    @Override
    public void run(String... args) {
        log.info("Starting Outbox Relay...");
        poll();
    }

    private void poll() {
        Flux.interval(Duration.ofSeconds(1))
            .takeWhile(tick -> running)
            .subscribe(tick -> processOutbox().block());
    }

    private Mono<Void> processOutbox() {
        return outboxRepository.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()
                .flatMap(this::publishAndMark)
                .then();
    }

    private Mono<OutboxEntity> publishAndMark(OutboxEntity outbox) {
        return Mono.fromCallable(() -> {
                    Map<String, Object> payload = objectMapper.readValue(outbox.getPayload(), Map.class);
                    kafkaPublisher.publish(outbox.getTopic(), payload);
                    return outbox;
                })
                .doOnSuccess(o -> {
                    o.setPublishedAt(Instant.now());
                    outboxRepository.save(o).block();
                    log.info("Published event: {} to topic: {}", o.getEventType(), o.getTopic());
                })
                .doOnError(e -> log.error("Error publishing event: {}", e.getMessage()));
    }

    public void stop() {
        running = false;
    }
}
