package hu.studybuddy.app.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import hu.studybuddy.app.data.entity.Subject;

import java.util.List;

@Dao
public interface SubjectDao {

    @Insert
    void insert(Subject subject);

    @Update
    void update(Subject subject);

    @Delete
    void delete(Subject subject);

    @Query("SELECT * FROM subjects ORDER BY name ASC")
    List<Subject> getAllSubjects();

    @Query("SELECT * FROM subjects WHERE id = :subjectId LIMIT 1")
    Subject getSubjectById(int subjectId);

    @Query("SELECT * FROM subjects WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    List<Subject> searchSubjects(String searchQuery);
}