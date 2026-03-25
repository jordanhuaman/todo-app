package jordan.backend.todo_list_spring.auth.framework.input.rest;

import lombok.Getter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/")
public class HealthCheckRestAdapter {

    @GetMapping
    public Mono<String> check() {
        return Mono.just("Hello");
    }

//    @Getter.AnyAnnotation
}
