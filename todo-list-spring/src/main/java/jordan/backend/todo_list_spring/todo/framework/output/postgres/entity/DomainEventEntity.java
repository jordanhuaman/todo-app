package jordan.backend.todo_list_spring.todo.framework.output.postgres.entity;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Getter
@Table("todo_events")
public class DomainEventEntity {

    @Id
    private Long id;
    
    @Column("aggregate_id")
    private UUID aggregateId;
    
    @Column("event_type")
    private String eventType;
    
    @Column("payload")
    private String payload;
    
    private Integer version;
    
    @Column("occurred_on")
    private Instant occurredOn;

    public DomainEventEntity() {
    }

    public DomainEventEntity(UUID aggregateId, String eventType, String payload, Integer version, Instant occurredOn) {
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.version = version;
        this.occurredOn = occurredOn;
    }
}
