package jordan.backend.todo_list_spring.todo.domain.specification;

import jordan.backend.todo_list_spring.todo.domain.entity.State;
import jordan.backend.todo_list_spring.todo.domain.entity.Todo;

public final class TaskCanBeCompletedSpecification extends AbstractSpecification<Todo> {

    @Override
    public boolean isSatisfiedBy(Todo todo) {
        boolean hasAtLeastOneAssignee = todo.hasAtLeastOneAssignee();
        boolean hasNoBlockingDependencies = todo.hasNoBlockingDependencies();
        boolean isInProgress = todo.isInProgress();
        
        return hasAtLeastOneAssignee && hasNoBlockingDependencies && isInProgress;
    }
}
