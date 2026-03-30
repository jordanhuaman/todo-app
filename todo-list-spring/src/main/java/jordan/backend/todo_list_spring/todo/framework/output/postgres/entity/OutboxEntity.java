package jordan.backend.todo_list_spring.todo.framework.output.postgres.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Table("outbox")
public class OutboxEntity {

    @Id
    private Long id;

    @Column("event_type")
    private String eventType;

    @Column("topic")
    private String topic;

    @Column("payload")
    private String payload;

    @Column("created_at")
    private Instant createdAt;

    @Column("published_at")
    private Instant publishedAt;

    public OutboxEntity() {
    }

    public OutboxEntity(String eventType, String topic, String payload) {
        this.eventType = eventType;
        this.topic = topic;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public boolean isPublished() {
        return publishedAt != null;
    }
}
