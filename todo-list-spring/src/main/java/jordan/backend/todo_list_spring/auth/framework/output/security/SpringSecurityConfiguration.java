package jordan.backend.todo_list_spring.auth.framework.output.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

import static org.springframework.security.authorization.AuthorityReactiveAuthorizationManager.hasRole;

//@Configuration
public class SpringSecurityConfiguration {
//        @Bean
//    SecurityWebFilterChain springWebFilterChain(ServerHttpSecurity http) {
//        http
//                .authorizeExchange((authorize) -> authorize
//                        .pathMatchers("/").permitAll()
//                        .pathMatchers("/resources/**", "/signup", "/about").permitAll()
//                        .pathMatchers("/admin/**").hasRole("ADMIN")
//                        .pathMatchers("/todos").hasRole("USER")
//                        .pathMatchers("/db/**").access((authentication, context) ->
//                                hasRole("ADMIN")
//                                        .authorize(authentication, context)
//                                        .filter(decision -> !decision.isGranted())
//                                        .switchIfEmpty(hasRole("DBA")
//                                                .authorize(authentication, context))
//                        )
//                        .anyExchange().denyAll()
//                );
//        return http.build();
//    }
}
