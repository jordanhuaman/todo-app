package jordan.backend.todo_list_spring.auth.application.ports.ouput;

import jordan.backend.todo_list_spring.auth.domain.entity.User;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AuthRepositoryPort {
    Mono<User> findByEmail(String email);
    Mono<User> createUser(UUID id, String email, String provider, String providerId, String name, String role);
    Mono<User> findByProviderAndProviderId(String provider, String providerId);
}
