package jordan.backend.todo_list_spring.todo.framework.output.postgres.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jordan.backend.todo_list_spring.todo.domain.repository.TodoRepository;
import jordan.backend.todo_list_spring.todo.domain.service.TodoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    @Bean
    public TodoDomainService todoDomainService(TodoRepository todoRepository) {
        return new TodoDomainService(todoRepository);
    }
}
