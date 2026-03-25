package jordan.backend.todo_list_spring.auth.framework.output.postgres;

import jordan.backend.todo_list_spring.auth.application.ports.ouput.AuthRepositoryPort;
import jordan.backend.todo_list_spring.auth.domain.entity.User;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public class AuthRepositoryAdapter implements AuthRepositoryPort {

    private final UserRepository userRepository;

    public AuthRepositoryAdapter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Mono<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Mono<User> createUser(UUID id, String email, String provider, String providerId, String name, String role) {
        return userRepository.createUser(id, email, provider, providerId, name, role);
    }

    @Override
    public Mono<User> findByProviderAndProviderId(String provider, String providerId) {
        return userRepository.findByProviderAndProviderId(provider, providerId);
    }
}
