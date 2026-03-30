package jordan.backend.todo_list_spring.todo.domain.entity;

import jordan.backend.todo_list_spring.todo.domain.event.*;
import jordan.backend.todo_list_spring.todo.domain.service.BusinessException;
import jordan.backend.todo_list_spring.todo.domain.service.DomainEvent;
import jordan.backend.todo_list_spring.todo.domain.vo.*;

import java.time.Instant;
import java.util.*;

public final class Todo {
    private static final int MAX_ASSIGNEES = 10;

    private TodoId id;
    private OwnerId ownerId;
    private Title title;
    private Priority priority;
    private State state;
    private DueDate dueDate;
    private Map<String, Todo_Assignments> assignments;
    private Set<String> blockedByIds;
    private Set<String> subtaskIds;
    private int version;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Todo() {
    }

    public static Todo create(TodoId id, OwnerId ownerId, Title title, Priority priority, DueDate dueDate) {
        Todo todo = new Todo();
        todo.id = id;
        todo.ownerId = ownerId;
        todo.title = title;
        todo.priority = priority;
        todo.state = State.BACKLOG;
        todo.dueDate = dueDate;
        todo.assignments = new HashMap<>();
        todo.blockedByIds = new HashSet<>();
        todo.subtaskIds = new HashSet<>();
        todo.version = 0;

        todo.recordEvent(new TodoCreatedEvent(
            id.getValue(),
            ownerId.getValue(),
            title.getValue(),
            priority,
            dueDate != null ? dueDate.getValue() : null
        ));

        return todo;
    }

    public static Todo reconstitute(List<DomainEvent> events) {
        Todo todo = new Todo();
        todo.assignments = new HashMap<>();
        todo.blockedByIds = new HashSet<>();
        todo.subtaskIds = new HashSet<>();
        todo.version = 0;

        for (DomainEvent event : events) {
            todo.apply(event);
        }
        return todo;
    }

    public void assignUser(String userId, AssignmentRole role) {
        if (state.isTerminal()) {
            throw new BusinessException("Cannot assign a user to a closed task.", 400);
        }
        if (assignments.containsKey(userId)) {
            throw new BusinessException("User is already assigned to this task.", 400);
        }
        if (assignments.size() >= MAX_ASSIGNEES) {
            throw new BusinessException("Task has reached the maximum of " + MAX_ASSIGNEES + " assignees.", 400);
        }

        Todo_Assignments assignment = Todo_Assignments.create(id, userId, role);
        assignments.put(userId, assignment);

        recordEvent(new TodoAssignedEvent(id.getValue(), userId, role, Instant.now()));
    }

    public void escalatePriority(Priority newPriority) {
        if (!Priority.isHigherThan(newPriority, this.priority)) {
            return;
        }
        Priority oldPriority = this.priority;
        this.priority = newPriority;

        recordEvent(new TodoPriorityEscalatedEvent(id.getValue(), oldPriority, newPriority));
    }

    public void complete() {
        if (state != State.IN_PROGRESS && state != State.IN_REVIEW) {
            throw new BusinessException("Task must be IN_PROGRESS or IN_REVIEW to be completed.", 400);
        }
        if (assignments.isEmpty()) {
            throw new BusinessException("Task must have at least one assignee to be completed.", 400);
        }
        if (!blockedByIds.isEmpty()) {
            throw new BusinessException("Task has blocking dependencies and cannot be completed.", 400);
        }

        State oldState = this.state;
        this.state = State.DONE;

        recordEvent(new TodoStatusChangedEvent(id.getValue(), oldState, State.DONE));
        recordEvent(new TodoCompletedEvent(id.getValue(), ownerId.getValue(), Instant.now()));
    }

    public void changeStatus(State newState) {
        if (!state.canTransitionTo(newState)) {
            throw new BusinessException("Invalid status transition from " + state + " to " + newState, 400);
        }
        State oldState = this.state;
        this.state = newState;

        recordEvent(new TodoStatusChangedEvent(id.getValue(), oldState, newState));
    }

    public void addBlockedBy(String blockedByTodoId) {
        this.blockedByIds.add(blockedByTodoId);
    }

    public void removeBlockedBy(String blockedByTodoId) {
        this.blockedByIds.remove(blockedByTodoId);
    }

    public void addSubtask(String subtaskId) {
        this.subtaskIds.add(subtaskId);
    }

    private void recordEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }

    public boolean hasPendingEvents() {
        return !domainEvents.isEmpty();
    }

    private void apply(DomainEvent event) {
        switch (event.getEventType()) {
            case "todo.created":
                applyTodoCreated((TodoCreatedEvent) event);
                break;
            case "todo.assigned":
                applyTodoAssigned((TodoAssignedEvent) event);
                break;
            case "todo.priority_escalated":
                applyPriorityEscalated((TodoPriorityEscalatedEvent) event);
                break;
            case "todo.status_changed":
                applyStatusChanged((TodoStatusChangedEvent) event);
                break;
            case "todo.completed":
                applyTodoCompleted((TodoCompletedEvent) event);
                break;
        }
        version++;
    }

    private void applyTodoCreated(TodoCreatedEvent event) {
        this.id = TodoId.of(event.getAggregateId());
        this.ownerId = OwnerId.of(event.getOwnerId());
        this.title = Title.of(event.getTitle());
        this.priority = event.getPriority();
        this.state = State.BACKLOG;
        this.dueDate = event.getDueDate() != null ? DueDate.of(event.getDueDate()) : null;
    }

    private void applyTodoAssigned(TodoAssignedEvent event) {
        Todo_Assignments assignment = Todo_Assignments.create(id, event.getUserId(), event.getRole());
        assignments.put(event.getUserId(), assignment);
    }

    private void applyPriorityEscalated(TodoPriorityEscalatedEvent event) {
        this.priority = event.getNewPriority();
    }

    private void applyStatusChanged(TodoStatusChangedEvent event) {
        this.state = event.getTo();
    }

    private void applyTodoCompleted(TodoCompletedEvent event) {
        this.state = State.DONE;
    }

    public TodoId getId() {
        return id;
    }

    public OwnerId getOwnerId() {
        return ownerId;
    }

    public Title getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public State getState() {
        return state;
    }

    public DueDate getDueDate() {
        return dueDate;
    }

    public List<Todo_Assignments> getAssignments() {
        return new ArrayList<>(assignments.values());
    }

    public Set<String> getBlockedByIds() {
        return Collections.unmodifiableSet(blockedByIds);
    }

    public Set<String> getSubtaskIds() {
        return Collections.unmodifiableSet(subtaskIds);
    }

    public int getVersion() {
        return version;
    }

    public boolean hasAtLeastOneAssignee() {
        return !assignments.isEmpty();
    }

    public boolean hasNoBlockingDependencies() {
        return blockedByIds.isEmpty();
    }

    public boolean isInProgress() {
        return state == State.IN_PROGRESS || state == State.IN_REVIEW;
    }
}
