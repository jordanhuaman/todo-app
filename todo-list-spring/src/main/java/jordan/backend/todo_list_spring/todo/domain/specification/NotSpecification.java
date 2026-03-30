package jordan.backend.todo_list_spring.todo.domain.specification;

public final class NotSpecification<T> extends AbstractSpecification<T> {

    private final Specification<T> spec;

    public NotSpecification(final Specification<T> spec) {
        this.spec = spec;
    }

    @Override
    public boolean isSatisfiedBy(T t) {
        return !spec.isSatisfiedBy(t);
    }
}
