package jordan.backend.todo_list_spring.todo.domain.vo;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public final class DueDate {
    private final LocalDate value;

    private DueDate(LocalDate value) {
        if (value == null) {
            throw new IllegalArgumentException("DueDate must be a valid date.");
        }
        this.value = value;
    }

    public static DueDate of(LocalDate date) {
        return new DueDate(date);
    }

    public static DueDate of(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("DueDate must be a valid date.");
        }
        return new DueDate(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
    }

    public LocalDate getValue() {
        return value;
    }

    public boolean isInThePast() {
        return value.isBefore(LocalDate.now());
    }

    public boolean isInThePast(LocalDate referenceDate) {
        return value.isBefore(referenceDate);
    }

    public long daysFromNow() {
        LocalDate now = LocalDate.now();
        return java.time.temporal.ChronoUnit.DAYS.between(now, value);
    }

    public long daysFromNow(LocalDate referenceDate) {
        return java.time.temporal.ChronoUnit.DAYS.between(referenceDate, value);
    }

    public boolean isSameDayAs(DueDate other) {
        return value.equals(other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DueDate dueDate = (DueDate) o;
        return value.equals(dueDate.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
