package hu.studybuddy.app.data.entity;

public class TaskStatistics {
    private final int total;
    private final int completed;

    public TaskStatistics(int total, int completed) {
        this.total = total;
        this.completed = completed;
    }

    public int getTotal() { return total; }
    public int getCompleted() { return completed; }
    public int getRemaining() { return total - completed; }

    public int getCompletionPercent() {
        return total == 0 ? 0 : Math.round(completed * 100f / total);
    }
}
