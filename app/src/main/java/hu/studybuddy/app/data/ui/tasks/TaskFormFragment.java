package hu.studybuddy.app.data.ui.tasks;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.Subject;
import hu.studybuddy.app.data.entity.Task;
import hu.studybuddy.app.data.repository.SubjectRepository;
import hu.studybuddy.app.data.repository.TaskRepository;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TaskFormFragment extends Fragment {

    public static final String ARG_TASK_ID = "task_id";

    private EditText titleInput;
    private EditText descriptionInput;
    private Spinner subjectSpinner;
    private Spinner prioritySpinner;
    private CheckBox completedCheckBox;
    private TextView dueDateButton;
    private Button saveButton;
    private Button addSubjectButton;
    private TaskRepository taskRepository;
    private SubjectRepository subjectRepository;
    private final List<Integer> subjectIds = new ArrayList<>();
    private final String[] priorityValues = {
            Task.PRIORITY_LOW, Task.PRIORITY_MEDIUM, Task.PRIORITY_HIGH
    };
    private int taskId = -1;
    private int selectedSubjectId = -1;
    private long dueDate = defaultDueDate();
    private Task loadedTask;
    private boolean subjectsLoaded;
    private boolean taskLoaded;
    private boolean taskApplied;
    private boolean returningFromSubjectForm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getArguments() != null) {
            taskId = getArguments().getInt(ARG_TASK_ID, -1);
        }
        taskRepository = new TaskRepository(requireContext());
        subjectRepository = new SubjectRepository(requireContext());

        TextView title = view.findViewById(R.id.textTaskFormTitle);
        titleInput = view.findViewById(R.id.editTaskTitle);
        descriptionInput = view.findViewById(R.id.editTaskDescription);
        subjectSpinner = view.findViewById(R.id.spinnerTaskSubject);
        prioritySpinner = view.findViewById(R.id.spinnerTaskPriority);
        completedCheckBox = view.findViewById(R.id.checkTaskFormCompleted);
        dueDateButton = view.findViewById(R.id.buttonChooseDueDate);
        saveButton = view.findViewById(R.id.buttonSaveTask);
        Button deleteButton = view.findViewById(R.id.buttonDeleteTask);
        addSubjectButton = view.findViewById(R.id.buttonAddSubjectForTask);

        boolean editing = taskId != -1;
        title.setText(editing ? R.string.edit_task : R.string.add_task);
        completedCheckBox.setVisibility(editing ? View.VISIBLE : View.GONE);
        deleteButton.setVisibility(editing ? View.VISIBLE : View.GONE);
        dueDateButton.setOnClickListener(v -> showDatePicker());
        prioritySpinner.setAdapter(priorityAdapter());
        prioritySpinner.setSelection(1);
        saveButton.setOnClickListener(v -> saveTask());
        deleteButton.setOnClickListener(v -> confirmDelete());
        addSubjectButton.setOnClickListener(v -> openSubjectForm());
        updateDueDateLabel();
        loadSubjects();

        if (editing) {
            taskRepository.getTaskById(taskId,
                    new TaskRepository.ResultCallback<Task>() {
                        @Override
                        public void onSuccess(Task task) {
                            if (!isAdded()) return;
                            if (task == null) {
                                Toast.makeText(requireContext(), R.string.task_not_found,
                                        Toast.LENGTH_LONG).show();
                                returnToTasks();
                                return;
                            }
                            loadedTask = task;
                            taskLoaded = true;
                            applyLoadedTaskIfReady();
                        }

                        @Override
                        public void onError(Exception exception) {
                            showError();
                        }
                    });
        } else {
            taskLoaded = true;
            taskApplied = true;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (returningFromSubjectForm && subjectRepository != null) {
            returningFromSubjectForm = false;
            loadSubjects();
        }
    }

    private ArrayAdapter<CharSequence> priorityAdapter() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.task_priorities,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void loadSubjects() {
        subjectRepository.getAllSubjects(subjects -> {
            if (!isAdded() || subjectSpinner == null) return;
            List<String> labels = new ArrayList<>();
            subjectIds.clear();
            if (subjects != null) {
                for (Subject subject : subjects) {
                    labels.add(subject.getName());
                    subjectIds.add(subject.getId());
                }
            }
            subjectsLoaded = true;
            if (labels.isEmpty()) {
                labels.add(getString(R.string.no_subjects_for_task));
                subjectIds.add(-1);
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, labels);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            subjectSpinner.setAdapter(adapter);
            boolean hasSubjects = subjects != null && !subjects.isEmpty();
            subjectSpinner.setEnabled(hasSubjects);
            saveButton.setEnabled(hasSubjects);
            addSubjectButton.setVisibility(hasSubjects ? View.GONE : View.VISIBLE);
            applyLoadedTaskIfReady();
            selectCurrentSubject();
        });
    }

    private void applyLoadedTaskIfReady() {
        if (taskId == -1 || taskApplied || !taskLoaded || !subjectsLoaded || loadedTask == null) {
            return;
        }
        taskApplied = true;
        titleInput.setText(loadedTask.getTitle());
        descriptionInput.setText(loadedTask.getDescription());
        selectedSubjectId = loadedTask.getSubjectId();
        dueDate = loadedTask.getDueDate();
        completedCheckBox.setChecked(loadedTask.isCompleted());
        for (int i = 0; i < priorityValues.length; i++) {
            if (priorityValues[i].equals(loadedTask.getPriority())) {
                prioritySpinner.setSelection(i);
                break;
            }
        }
        updateDueDateLabel();
        selectCurrentSubject();
    }

    private void selectCurrentSubject() {
        if (subjectIds.isEmpty()) return;
        int position = subjectIds.indexOf(selectedSubjectId);
        subjectSpinner.setSelection(Math.max(0, position));
        if (selectedSubjectId == -1) {
            selectedSubjectId = subjectIds.get(0);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(dueDate);
        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day, 12, 0, 0);
            selected.set(Calendar.MILLISECOND, 0);
            dueDate = selected.getTimeInMillis();
            updateDueDateLabel();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDueDateLabel() {
        if (dueDateButton != null) {
            dueDateButton.setText(getString(R.string.task_due_date,
                    DateFormat.getDateInstance(DateFormat.MEDIUM).format(dueDate)));
        }
    }

    private void saveTask() {
        String title = titleInput.getText().toString().trim();
        if (title.isEmpty()) {
            titleInput.setError(getString(R.string.error_empty_task_title));
            titleInput.requestFocus();
            return;
        }
        int position = subjectSpinner.getSelectedItemPosition();
        if (position < 0 || position >= subjectIds.size() || subjectIds.get(position) < 0) {
            Toast.makeText(requireContext(), R.string.no_subjects_for_task,
                    Toast.LENGTH_LONG).show();
            return;
        }
        String priority = priorityValues[Math.min(prioritySpinner.getSelectedItemPosition(),
                priorityValues.length - 1)];
        Task task = new Task(title, descriptionInput.getText().toString().trim(),
                subjectIds.get(position), dueDate, priority,
                taskId != -1 && completedCheckBox.isChecked());
        saveButton.setEnabled(false);
        if (taskId == -1) {
            taskRepository.insert(task, insertCallback());
        } else {
            task.setId(taskId);
            taskRepository.update(task, operationCallback());
        }
    }

    private TaskRepository.ResultCallback<Boolean> operationCallback() {
        return new TaskRepository.ResultCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                if (!isAdded()) return;
                if (!Boolean.TRUE.equals(result)) {
                    saveButton.setEnabled(true);
                    showError();
                    return;
                }
                Toast.makeText(requireContext(), taskId == -1
                        ? R.string.task_saved : R.string.task_updated,
                        Toast.LENGTH_SHORT).show();
                returnToTasks();
            }

            @Override
            public void onError(Exception exception) {
                if (isAdded() && saveButton != null) saveButton.setEnabled(true);
                showError();
            }
        };
    }

    private TaskRepository.ResultCallback<Long> insertCallback() {
        return new TaskRepository.ResultCallback<Long>() {
            @Override public void onSuccess(Long result) {
                if (!isAdded()) return;
                if (result == null || result <= 0) {
                    saveButton.setEnabled(true);
                    showError();
                    return;
                }
                Toast.makeText(requireContext(), R.string.task_saved, Toast.LENGTH_SHORT).show();
                returnToTasks();
            }
            @Override public void onError(Exception exception) {
                if (isAdded() && saveButton != null) saveButton.setEnabled(true);
                showError();
            }
        };
    }

    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_task_title)
                .setMessage(R.string.delete_task_confirmation)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteTask())
                .show();
    }

    private void deleteTask() {
        if (loadedTask == null) return;
        taskRepository.delete(loadedTask,
                new TaskRepository.ResultCallback<Boolean>() {
                    @Override public void onSuccess(Boolean result) {
                        if (!isAdded()) return;
                        if (!Boolean.TRUE.equals(result)) {
                            showError();
                            return;
                        }
                        Toast.makeText(requireContext(), R.string.task_deleted,
                                Toast.LENGTH_SHORT).show();
                        returnToTasks();
                    }
                    @Override public void onError(Exception exception) { showError(); }
                });
    }

    private void openSubjectForm() {
        returningFromSubjectForm = true;
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer,
                        new hu.studybuddy.app.data.ui.subjects.SubjectFormFragment())
                .addToBackStack("subject_form_from_task")
                .commit();
    }

    private void returnToTasks() {
        if (isAdded()) {
            requireActivity().getSupportFragmentManager().popBackStack();
        }
    }

    private void showError() {
        if (isAdded()) {
            Toast.makeText(requireContext(), R.string.task_operation_error,
                    Toast.LENGTH_LONG).show();
        }
    }

    private static long defaultDueDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 12);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }
}
