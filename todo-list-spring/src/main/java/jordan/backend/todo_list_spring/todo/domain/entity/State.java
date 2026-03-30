package jordan.backend.todo_list_spring.todo.domain.entity;

import java.util.List;
import java.util.Map;
import java.util.Set;

public enum State {
    BACKLOG,
    IN_PROGRESS,
    IN_REVIEW,
    DONE,
    CANCELLED;

    private static final Map<State, List<State>> TRANSITIONS = Map.of(
        BACKLOG, List.of(IN_PROGRESS, CANCELLED),
        IN_PROGRESS, List.of(IN_REVIEW, DONE, CANCELLED),
        IN_REVIEW, List.of(IN_PROGRESS, DONE, CANCELLED),
        DONE, List.of(),
        CANCELLED, List.of()
    );

    public static boolean isTerminal(State status) {
        return status == DONE || status == CANCELLED;
    }

    public static boolean canTransitionTo(State from, State to) {
        List<State> allowedTransitions = TRANSITIONS.get(from);
        return allowedTransitions != null && allowedTransitions.contains(to);
    }

    public boolean isTerminal() {
        return isTerminal(this);
    }

    public boolean canTransitionTo(State to) {
        return canTransitionTo(this, to);
    }
}
