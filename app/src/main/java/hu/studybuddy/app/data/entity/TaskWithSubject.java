package hu.studybuddy.app.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

public class TaskWithSubject {
    @Embedded
    public Task task;

    @ColumnInfo(name = "subjectName")
    public String subjectName;
}
