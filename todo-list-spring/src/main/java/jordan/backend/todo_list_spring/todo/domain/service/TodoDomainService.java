package jordan.backend.todo_list_spring.todo.domain.service;

import jordan.backend.todo_list_spring.todo.domain.entity.Todo;
import jordan.backend.todo_list_spring.todo.domain.policy.DueDateReminderPolicy;
import jordan.backend.todo_list_spring.todo.domain.policy.PriorityEscalationPolicy;
import jordan.backend.todo_list_spring.todo.domain.repository.TodoRepository;
import jordan.backend.todo_list_spring.todo.domain.specification.OverdueTaskSpecification;
import jordan.backend.todo_list_spring.todo.domain.specification.TaskCanBeCompletedSpecification;
import jordan.backend.todo_list_spring.todo.domain.vo.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class TodoDomainService {

    private static final int MAX_ACTIVE_TODOS_PER_USER = 100;

    private final TodoRepository todoRepository;
    private final OverdueTaskSpecification overdueSpec;
    private final TaskCanBeCompletedSpecification canCompleteSpec;
    private final PriorityEscalationPolicy escalationPolicy;
    private final DueDateReminderPolicy reminderPolicy;

    public TodoDomainService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
        this.overdueSpec = new OverdueTaskSpecification();
        this.canCompleteSpec = new TaskCanBeCompletedSpecification();
        this.escalationPolicy = new PriorityEscalationPolicy();
        this.reminderPolicy = new DueDateReminderPolicy();
    }

    public Todo createTodo(OwnerId ownerId, Title title, Priority priority, DueDate dueDate) {
        int activeCount = todoRepository.countActiveByOwner(ownerId);
        if (activeCount >= MAX_ACTIVE_TODOS_PER_USER) {
            throw new BusinessException(
                "Cannot create todo: user has reached the limit of " + MAX_ACTIVE_TODOS_PER_USER + " active tasks.",
                400
            );
        }

        TodoId id = TodoId.generate();
        return Todo.create(id, ownerId, title, priority, dueDate);
    }

    public List<Todo> escalateOverdueTodos(List<Todo> todos) {
        List<Todo> escalated = new ArrayList<>();

        for (Todo todo : todos) {
            if (!overdueSpec.isSatisfiedBy(todo)) {
                continue;
            }

            if (todo.getDueDate() == null) {
                continue;
            }

            long daysOverdue = Math.abs(todo.getDueDate().daysFromNow());
            Priority newPriority = escalationPolicy.apply(todo.getPriority(), daysOverdue);

            if (Priority.isHigherThan(newPriority, todo.getPriority())) {
                todo.escalatePriority(newPriority);
                escalated.add(todo);
            }
        }

        return escalated;
    }

    public void completeTodo(Todo todo) {
        if (!canCompleteSpec.isSatisfiedBy(todo)) {
            throw new BusinessException(
                "Todo cannot be completed: ensure it is in progress, has at least one assignee, and has no blocking dependencies.",
                400
            );
        }
        todo.complete();
    }

    public LocalDate calculateReminderDate(Todo todo) {
        if (todo.getDueDate() == null) {
            return null;
        }

        LocalDate dueDate = todo.getDueDate().getValue();
        return reminderPolicy.calculateReminderDate(dueDate, todo.getPriority());
    }

    public OverdueTaskSpecification getOverdueSpec() {
        return overdueSpec;
    }

    public TaskCanBeCompletedSpecification getCanCompleteSpec() {
        return canCompleteSpec;
    }

    public PriorityEscalationPolicy getEscalationPolicy() {
        return escalationPolicy;
    }

    public DueDateReminderPolicy getReminderPolicy() {
        return reminderPolicy;
    }
}
