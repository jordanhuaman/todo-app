package jordan.backend.todo_list_spring.config;

import jordan.backend.todo_list_spring.todo.domain.entity.State;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@Component
@WritingConverter
public class StateToStringConverter implements Converter<State, String> {
    @Override
    public String convert(State source) {
        return source.name();
    }
}