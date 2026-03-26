package jordan.backend.todo_list_spring.todo.domain.specification;

public sealed interface Specification<T> permits AbstractSpecification  {
    boolean isSatisfiedBy(T t);
    Specification<T> and(Specification<T> other);
    Specification<T> or(Specification<T> other);
    Specification<T> not(Specification<T> other);
}
