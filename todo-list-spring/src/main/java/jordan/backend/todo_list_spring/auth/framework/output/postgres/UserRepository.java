package jordan.backend.todo_list_spring.auth.framework.output.postgres;

import jordan.backend.todo_list_spring.auth.domain.entity.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserRepository extends ReactiveCrudRepository<User, UUID> {

    @Query("SELECT * FROM app_user WHERE email = :email")
    Mono<User> findByEmail(String email);

    @Query("INSERT INTO app_user (id, email, provider, provider_id, name, role) VALUES (:id, :email, :provider, :provider_id, :name, :role)")
    Mono<User> createUser(UUID id, String email, String provider, String providerId, String name, String role);

    @Query("SELECT * FROM app_user WHERE provider = :provider AND provider_id = :provider_id")
    Mono<User> findByProviderAndProviderId(String provider, String providerId);
}
