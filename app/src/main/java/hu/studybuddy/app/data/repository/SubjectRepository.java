package hu.studybuddy.app.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import hu.studybuddy.app.data.AppDatabase;
import hu.studybuddy.app.data.dao.SubjectDao;
import hu.studybuddy.app.data.entity.Subject;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubjectRepository {

    private final SubjectDao subjectDao;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public SubjectRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        subjectDao = database.subjectDao();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(Exception exception);
    }

    public interface SubjectCallback {
        void onSubjectsLoaded(List<Subject> subjects);
    }

    public interface SubjectDetailCallback {
        void onSubjectLoaded(Subject subject);
    }

    public void insert(Subject subject, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                subjectDao.insert(subject);

                if (callback != null) {
                    mainHandler.post(callback::onSuccess);
                }
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    public void update(Subject subject, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                subjectDao.update(subject);

                if (callback != null) {
                    mainHandler.post(callback::onSuccess);
                }
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    public void delete(Subject subject, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                subjectDao.delete(subject);
                if (callback != null) {
                    mainHandler.post(callback::onSuccess);
                }
            } catch (Exception e) {
                notifyError(callback, e);
            }
        });
    }

    public void getAllSubjects(SubjectCallback callback) {
        executorService.execute(() -> {
            try {
                List<Subject> subjects = subjectDao.getAllSubjects();
                if (callback != null) {
                    mainHandler.post(() ->
                            callback.onSubjectsLoaded(subjects)
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSubjectsLoaded(null);
                    }
                });
            }
        });
    }

    public void searchSubjects(
            String searchQuery,
            SubjectCallback callback
    ) {
        executorService.execute(() -> {
            try {
                List<Subject> subjects =
                        subjectDao.searchSubjects(searchQuery);
                if (callback != null) {
                    mainHandler.post(() ->
                            callback.onSubjectsLoaded(subjects)
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSubjectsLoaded(null);
                    }
                });
            }
        });
    }

    public void getSubjectById(
            int subjectId,
            SubjectDetailCallback callback
    ) {
        executorService.execute(() -> {
            try {
                Subject subject =
                        subjectDao.getSubjectById(subjectId);
                if (callback != null) {
                    mainHandler.post(() ->
                            callback.onSubjectLoaded(subject)
                    );
                }

            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSubjectLoaded(null);
                    }
                });
            }
        });
    }

    private void notifyError(
            OperationCallback callback,
            Exception exception
    ) {
        if (callback != null) {
            mainHandler.post(() ->
                    callback.onError(exception)
            );
        }
    }
}
