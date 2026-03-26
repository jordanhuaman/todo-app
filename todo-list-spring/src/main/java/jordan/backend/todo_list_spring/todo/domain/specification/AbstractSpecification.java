package jordan.backend.todo_list_spring.todo.domain.specification;

public abstract sealed class AbstractSpecification<T> implements Specification<T> permits AndSpecification, CreateTodoSpecification {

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
        return null;
    }

    @Override
    public Specification<T> not(Specification<T> other) {
        return null;
    }
}
