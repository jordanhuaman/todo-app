package jordan.backend.todo_list_spring.todo.domain.specification;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;

public final class MaxAssigneesSpecification extends AbstractSpecification<Todo> {
    
    private final int maxAllowed;

    public MaxAssigneesSpecification() {
        this(10);
    }

    public MaxAssigneesSpecification(int maxAllowed) {
        this.maxAllowed = maxAllowed;
    }

    @Override
    public boolean isSatisfiedBy(Todo todo) {
        return todo.getAssignments().size() < maxAllowed;
    }
}
