package jordan.backend.todo_list_spring.todo.domain.vo;

public final class Title {
    private static final int MAX_LENGTH = 255;

    private final String value;

    private Title(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if (value.trim().length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Title cannot exceed " + MAX_LENGTH + " characters.");
        }
        this.value = value.trim();
    }

    public static Title of(String raw) {
        return new Title(raw);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Title title = (Title) o;
        return value.equals(title.value);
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
