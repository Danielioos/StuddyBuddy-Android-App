package hu.studybuddy.app.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import hu.studybuddy.app.data.entity.Task;
import hu.studybuddy.app.data.entity.TaskWithSubject;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    long insert(Task task);

    @Update
    int update(Task task);

    @Delete
    int delete(Task task);

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    Task getTaskById(int taskId);

    @Query("SELECT tasks.*, subjects.name AS subjectName " +
            "FROM tasks INNER JOIN subjects ON subjects.id = tasks.subjectId " +
            "WHERE (:query = '' OR tasks.title LIKE '%' || :query || '%' " +
            "OR tasks.description LIKE '%' || :query || '%' " +
            "OR subjects.name LIKE '%' || :query || '%') " +
            "AND (:completionFilter = -1 OR tasks.isCompleted = :completionFilter) " +
            "AND (:subjectId = 0 OR tasks.subjectId = :subjectId) " +
            "ORDER BY CASE WHEN :sortBy = 'priority' THEN " +
            "CASE tasks.priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END " +
            "ELSE 3 END ASC, " +
            "CASE WHEN :sortBy = 'dueDate' THEN tasks.dueDate ELSE 0 END ASC, " +
            "tasks.dueDate ASC, tasks.title COLLATE NOCASE ASC")
    List<TaskWithSubject> getTasks(String query, int completionFilter,
                                   int subjectId, String sortBy);

    @Query("SELECT tasks.*, subjects.name AS subjectName " +
            "FROM tasks INNER JOIN subjects ON subjects.id = tasks.subjectId " +
            "WHERE tasks.isCompleted = 0 AND tasks.dueDate >= :fromDate " +
            "ORDER BY tasks.dueDate ASC LIMIT :limit")
    List<TaskWithSubject> getUpcomingTasks(long fromDate, int limit);

    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate >= :startDate AND dueDate < :endDate")
    int countDueBetween(long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM tasks")
    int countAll();

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1")
    int countCompleted();

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :taskId")
    int setCompleted(int taskId, boolean completed);
}
