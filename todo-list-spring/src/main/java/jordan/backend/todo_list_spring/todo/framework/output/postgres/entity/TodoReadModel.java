package jordan.backend.todo_list_spring.todo.framework.output.postgres.entity;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Table("todo_read_model")
public class TodoReadModel {

    @Id
    private Long id;

    @Column("todo_id")
    private UUID todoId;

    @Column("owner_id")
    private UUID ownerId;

    @Column("owner_name")
    private String ownerName;

    @Column("title")
    private String title;

    @Column("status")
    private String status;

    @Column("priority")
    private String priority;

    @Column("due_date")
    private Instant dueDate;

    @Column("assignees")
    private String assigneesJson;

    @Column("blocked_by")
    private String blockedByJson;

    @Column("created_at")
    private Instant createdAt;

    @Column("updated_at")
    private Instant updatedAt;

    public TodoReadModel() {
    }

    public TodoReadModel(UUID todoId, UUID ownerId, String ownerName, String title, 
                         String status, String priority, Instant dueDate) {
        this.todoId = todoId;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.title = title;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.assigneesJson = "[]";
        this.blockedByJson = "[]";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void updateTitle(String title) {
        this.title = title;
        this.updatedAt = Instant.now();
    }

    public void updateStatus(String status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void updatePriority(String priority) {
        this.priority = priority;
        this.updatedAt = Instant.now();
    }

    public void updateDueDate(Instant dueDate) {
        this.dueDate = dueDate;
        this.updatedAt = Instant.now();
    }

    public void updateAssignees(String assigneesJson) {
        this.assigneesJson = assigneesJson;
        this.updatedAt = Instant.now();
    }

    public void updateBlockedBy(String blockedByJson) {
        this.blockedByJson = blockedByJson;
        this.updatedAt = Instant.now();
    }
}
