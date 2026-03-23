package jordan.backend.todo_list_spring.auth.framework.input.rest;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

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
}