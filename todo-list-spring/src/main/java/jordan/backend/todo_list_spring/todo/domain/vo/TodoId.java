package jordan.backend.todo_list_spring.todo.domain.vo;

import java.util.UUID;

public final class TodoId {
    private final String value;

    private TodoId(String value) {
        this.value = value;
    }

    public static TodoId generate() {
        return new TodoId(UUID.randomUUID().toString());
    }

    public static TodoId of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("TodoId cannot be empty.");
        }
        try {
            UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid TodoId: \"" + raw + "\" is not a valid UUID.");
        }
        return new TodoId(raw);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TodoId todoId = (TodoId) o;
        return value.equals(todoId.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
