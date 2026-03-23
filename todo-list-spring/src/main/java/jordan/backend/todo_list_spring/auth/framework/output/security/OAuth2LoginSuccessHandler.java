package jordan.backend.todo_list_spring.auth.framework.output.security;

import jordan.backend.todo_list_spring.auth.application.ports.input.OAuthUserService;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class OAuth2LoginSuccessHandler implements ServerAuthenticationSuccessHandler {
    @Autowired
    private OAuthUserService oAuth2UserService;

    @NullMarked
    @Override
    public Mono<Void> onAuthenticationSuccess(WebFilterExchange webFilterExchange, Authentication authentication) {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = token.getPrincipal();

        if (oAuth2User == null ){
            return Mono.error(new RuntimeException("OAuth2User not found"));
        }
        return oAuth2UserService.processOAuthUser(oAuth2User)
                .flatMap(user -> {
                    System.out.println("user logger: " + user.getName());
                    return webFilterExchange.getChain().filter(webFilterExchange.getExchange());
                });
    }
}
