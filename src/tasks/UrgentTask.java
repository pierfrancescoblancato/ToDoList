package tasks;
import java.time.LocalDateTime;
import java.util.Objects;

public class UrgentTask extends Task{
    private LocalDateTime deadline;

    public UrgentTask(String title, String description, LocalDateTime scheduledDateTime, Priority priority,
                      TaskStatus taskStatus, boolean favorites, LocalDateTime deadline) {
        super(title, description, scheduledDateTime, priority, taskStatus, favorites);
        this.deadline = deadline;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    @Override
    public String toString() {
        return "URGENT;" + getTitle() + ";" + (getDescription() == null ? "" : getDescription()) + ";" +
                getScheduledDateTime() + ";" + getPriority() + ";" +
                getTaskStatus() + ";" + isFavorites() + ";" + getDeadline();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof UrgentTask that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(deadline, that.deadline);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), deadline);
    }
}
