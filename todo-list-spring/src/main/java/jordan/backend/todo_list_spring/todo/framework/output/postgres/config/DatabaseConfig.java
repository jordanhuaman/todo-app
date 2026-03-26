package jordan.backend.todo_list_spring.todo.framework.output.postgres.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {
    @Bean
    public PostgresqlConnectionFactory connectionFactory() {
        return new PostgresqlConnectionFactory(
                PostgresqlConnectionConfiguration.builder()
                        .host("localhost")
                        .port(5432)
                        .database("your_db")
                        .username("your_user")
                        .password("your_password")
                        .codecRegistrar(EnumCodec.builder()
                                .withEnum("todo_state", State.class)
                                .build())
                        .build()
        );
    }
}
