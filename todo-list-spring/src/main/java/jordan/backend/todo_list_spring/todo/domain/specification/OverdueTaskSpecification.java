package jordan.backend.todo_list_spring.todo.domain.specification;

import jordan.backend.todo_list_spring.todo.domain.entity.State;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;

public final class OverdueTaskSpecification extends AbstractSpecification<Todo> {

    @Override
    public boolean isSatisfiedBy(Todo todo) {
        if (todo.getDueDate() == null) {
            return false;
        }
        
        boolean isPast = todo.getDueDate().isInThePast();
        boolean isNotTerminal = !State.isTerminal(todo.getState());
        
        return isPast && isNotTerminal;
    }
}
