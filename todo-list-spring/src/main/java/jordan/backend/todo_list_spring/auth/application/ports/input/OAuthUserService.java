package jordan.backend.todo_list_spring.auth.application.ports.input;

import jordan.backend.todo_list_spring.auth.application.ports.ouput.AuthRepositoryPort;
import jordan.backend.todo_list_spring.auth.domain.entity.User;
import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@AllArgsConstructor
@Service
public class OAuthUserService {
    private AuthRepositoryPort authRepositoryPort;

    public Mono<User> processOAuthUser(OAuth2User oauthUser) {

        String provider = "GOOGLE";
        String providerId = oauthUser.getAttribute("sub");
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");

        return authRepositoryPort
                .findByProviderAndProviderId(provider, providerId)
                .switchIfEmpty(registerNewUser(provider, providerId, email, name));
    }

    private Mono<User> registerNewUser(String provider, String providerId, String email, String name) {

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setProvider(provider);
        user.setProviderId(providerId);
        user.setEmail(email);
        user.setName(name);

        return authRepositoryPort.createUser(user.getId(), user.getEmail(), user.getProvider(), user.getProviderId(), user.getName());
    }
}
