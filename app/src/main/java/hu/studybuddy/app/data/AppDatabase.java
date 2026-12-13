package hu.studybuddy.app.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import hu.studybuddy.app.data.dao.TaskDao;
import hu.studybuddy.app.data.dao.SubjectDao;
import hu.studybuddy.app.data.entity.Subject;
import hu.studybuddy.app.data.entity.Task;

@Database(
        entities = {Subject.class, Task.class},
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tasks` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`title` TEXT NOT NULL, `description` TEXT, " +
                    "`subjectId` INTEGER NOT NULL, `dueDate` INTEGER NOT NULL, " +
                    "`priority` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE)");
            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tasks_subjectId` " +
                    "ON `tasks` (`subjectId`)");
        }
    };

    public abstract SubjectDao subjectDao();

    public abstract TaskDao taskDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "studybuddy_database"
                    ).addMigrations(MIGRATION_1_2).build();
                }
            }
        }
        return instance;
    }
}
