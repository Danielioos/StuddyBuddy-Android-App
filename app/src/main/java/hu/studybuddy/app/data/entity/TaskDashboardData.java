package hu.studybuddy.app.data.entity;

import java.util.List;

public class TaskDashboardData {
    private final int todayCount;
    private final TaskStatistics statistics;
    private final List<TaskWithSubject> upcomingTasks;

    public TaskDashboardData(int todayCount, TaskStatistics statistics,
                             List<TaskWithSubject> upcomingTasks) {
        this.todayCount = todayCount;
        this.statistics = statistics;
        this.upcomingTasks = upcomingTasks;
    }

    public int getTodayCount() { return todayCount; }
    public TaskStatistics getStatistics() { return statistics; }
    public List<TaskWithSubject> getUpcomingTasks() { return upcomingTasks; }
}
