package jordan.backend.todo_list_spring.todo.domain.vo;

import java.util.UUID;

public final class OwnerId {
    private final String value;

    private OwnerId(String value) {
        this.value = value;
    }

    public static OwnerId of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("OwnerId cannot be empty.");
        }
        try {
            UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid OwnerId: \"" + raw + "\" is not a valid UUID.");
        }
        return new OwnerId(raw);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OwnerId ownerId = (OwnerId) o;
        return value.equals(ownerId.value);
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
