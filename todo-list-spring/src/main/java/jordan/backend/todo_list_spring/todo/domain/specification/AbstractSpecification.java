package jordan.backend.todo_list_spring.todo.domain.specification;

public abstract sealed class AbstractSpecification<T> implements Specification<T> permits AndSpecification, OrSpecification, NotSpecification, CreateTodoSpecification, OverdueTaskSpecification, TaskCanBeCompletedSpecification, MaxAssigneesSpecification {

    @Override
    public boolean isSatisfiedBy(T t) {
        return false;
    }

    @Override
    public Specification<T> and(Specification<T> other) {
        return new AndSpecification<T>(this, other);
    }

    @Override
    public Specification<T> or(Specification<T> other) {
        return new OrSpecification<T>(this, other);
    }

    @Override
    public Specification<T> not() {
        return new NotSpecification<T>(this);
    }
}
