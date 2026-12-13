package hu.studybuddy.app.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import hu.studybuddy.app.data.AppDatabase;
import hu.studybuddy.app.data.dao.TaskDao;
import hu.studybuddy.app.data.entity.Task;
import hu.studybuddy.app.data.entity.TaskDashboardData;
import hu.studybuddy.app.data.entity.TaskStatistics;
import hu.studybuddy.app.data.entity.TaskWithSubject;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    public interface ResultCallback<T> {
        void onSuccess(T result);
        void onError(Exception exception);
    }

    private final TaskDao taskDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public TaskRepository(Context context) {
        taskDao = AppDatabase.getInstance(context).taskDao();
    }

    public void insert(Task task, ResultCallback<Long> callback) {
        execute(() -> taskDao.insert(task), callback);
    }

    public void update(Task task, ResultCallback<Boolean> callback) {
        execute(() -> taskDao.update(task) > 0, callback);
    }

    public void delete(Task task, ResultCallback<Boolean> callback) {
        execute(() -> taskDao.delete(task) > 0, callback);
    }

    public void setCompleted(int taskId, boolean completed,
                             ResultCallback<Boolean> callback) {
        execute(() -> taskDao.setCompleted(taskId, completed) > 0, callback);
    }

    public void getTaskById(int taskId, ResultCallback<Task> callback) {
        execute(() -> taskDao.getTaskById(taskId), callback);
    }

    public void getTasks(String query, int completionFilter, int subjectId,
                         String sortBy,
                         ResultCallback<List<TaskWithSubject>> callback) {
        execute(() -> taskDao.getTasks(query, completionFilter, subjectId, sortBy), callback);
    }

    public void getDashboardData(long todayStart, long tomorrowStart,
                                 ResultCallback<TaskDashboardData> callback) {
        executorService.execute(() -> {
            try {
                int todayCount = taskDao.countDueBetween(todayStart, tomorrowStart);
                TaskStatistics statistics = new TaskStatistics(
                        taskDao.countAll(), taskDao.countCompleted());
                List<TaskWithSubject> upcoming = taskDao.getUpcomingTasks(todayStart, 3);
                postSuccess(callback, new TaskDashboardData(todayCount, statistics, upcoming));
            } catch (Exception exception) {
                postError(callback, exception);
            }
        });
    }

    public void getStatistics(ResultCallback<TaskStatistics> callback) {
        executorService.execute(() -> {
            try {
                postSuccess(callback, new TaskStatistics(
                        taskDao.countAll(), taskDao.countCompleted()));
            } catch (Exception exception) {
                postError(callback, exception);
            }
        });
    }

    private <T> void execute(RepositoryOperation<T> operation,
                             ResultCallback<T> callback) {
        executorService.execute(() -> {
            try {
                postSuccess(callback, operation.run());
            } catch (Exception exception) {
                postError(callback, exception);
            }
        });
    }

    private <T> void postSuccess(ResultCallback<T> callback, T value) {
        if (callback != null) {
            mainHandler.post(() -> callback.onSuccess(value));
        }
    }

    private <T> void postError(ResultCallback<T> callback, Exception exception) {
        if (callback != null) {
            mainHandler.post(() -> callback.onError(exception));
        }
    }

    private interface RepositoryOperation<T> {
        T run();
    }
}
