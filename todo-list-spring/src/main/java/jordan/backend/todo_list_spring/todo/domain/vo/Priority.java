package jordan.backend.todo_list_spring.todo.domain.vo;

public enum Priority {
    LOW(0),
    MEDIUM(1),
    HIGH(2),
    CRITICAL(3);

    private final int order;

    Priority(int order) {
        this.order = order;
    }

    public int getOrder() {
        return order;
    }

    public static boolean isHigherThan(Priority a, Priority b) {
        return a.order > b.order;
    }

    public static Priority escalate(Priority current) {
        int idx = current.ordinal();
        Priority[] levels = Priority.values();
        return levels[Math.min(idx + 1, levels.length - 1)];
    }

    public static Priority fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Priority cannot be empty.");
        }
        try {
            return Priority.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Priority: \"" + value + "\". Valid values: LOW, MEDIUM, HIGH, CRITICAL");
        }
    }
}
