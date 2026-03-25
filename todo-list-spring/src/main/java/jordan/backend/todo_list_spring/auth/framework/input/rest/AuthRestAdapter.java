package jordan.backend.todo_list_spring.auth.framework.input.rest;

import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.security.Principal;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthRestAdapter {

    @GetMapping("/check")
    public Mono<String> check() {
        return Mono.just("Hello");
    }

    @GetMapping("/signup")
    public Mono<String> signup() {
        return Mono.just("Hello");
    }

    @GetMapping("/dev-login")
    public Mono<String> devLogin() {
        return Mono.just("""
            <!DOCTYPE html>
            <html>
            <body>
                <h2>Dev Login</h2>
                <form method="post" action="/auth/dev-login">
                    <input type="hidden" name="_csrf" value="${csrf.token}"/>
                    <button type="submit">Dev Login (click to authenticate)</button>
                </form>
            </body>
            </html>
            """);
    }

    @PostMapping("/dev-login")
    public Mono<String> devLoginPost() {
        return Mono.just("Dev authenticated - <a href='/todos'>Go to todos</a>");
    }

    @GetMapping("/me")
    public Mono<String> me(Principal principal, @AuthenticationPrincipal OAuth2User oauth2User) {
        if (principal != null) {
            return Mono.just("Logged in as: " + principal.getName());
        }
        if (oauth2User != null) {
            return Mono.just("OAuth2 user: " + oauth2User.getAttribute("name"));
        }
        return Mono.just("Not authenticated");
    }
}
