package jordan.backend.todo_list_spring.todo.framework.output.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class KafkaEventPublisher {

    public void publish(String topic, Map<String, Object> message) {
        log.info("Publishing to Kafka topic: {}, message: {}", topic, message);
    }
}
