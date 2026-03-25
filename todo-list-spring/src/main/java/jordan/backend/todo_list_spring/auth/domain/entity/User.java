package jordan.backend.todo_list_spring.auth.domain.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Getter
@Setter
@Table("app_user")
public class User {
    @Id
    private UUID id;

    private String email;
    private String provider;
    private String providerId;
    private String name;
    private String role;
}
