package hu.studybuddy.app.data.ui.tasks;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.Subject;
import hu.studybuddy.app.data.entity.Task;
import hu.studybuddy.app.data.repository.SubjectRepository;
import hu.studybuddy.app.data.repository.TaskRepository;

import java.util.ArrayList;
import java.util.List;

public class TasksFragment extends Fragment {

    private TaskRepository taskRepository;
    private SubjectRepository subjectRepository;
    private TaskAdapter adapter;
    private EditText searchField;
    private Spinner completionFilter;
    private Spinner subjectFilter;
    private Spinner sortOrder;
    private TextView emptyMessage;
    private RecyclerView tasksList;
    private final List<Integer> subjectIds = new ArrayList<>();
    private String query = "";
    private int selectedCompletion = -1;
    private int selectedSubjectId;
    private String selectedSort = "dueDate";
    private int requestId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        taskRepository = new TaskRepository(requireContext());
        subjectRepository = new SubjectRepository(requireContext());

        searchField = view.findViewById(R.id.editSearchTasks);
        completionFilter = view.findViewById(R.id.spinnerTaskStatusFilter);
        subjectFilter = view.findViewById(R.id.spinnerTaskSubjectFilter);
        sortOrder = view.findViewById(R.id.spinnerTaskSort);
        emptyMessage = view.findViewById(R.id.textNoTasks);
        tasksList = view.findViewById(R.id.recyclerTasks);
        tasksList.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TaskAdapter();
        adapter.setListener(new TaskAdapter.Listener() {
            @Override
            public void onTaskClick(Task task) {
                openTaskForm(task.getId());
            }

            @Override
            public void onCompletionChanged(Task task, boolean completed) {
                taskRepository.setCompleted(task.getId(), completed,
                        new TaskRepository.ResultCallback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean result) {
                                loadTasks();
                            }

                            @Override
                            public void onError(Exception exception) {
                                showError();
                            }
                        });
            }
        });
        tasksList.setAdapter(adapter);

        Button addTask = view.findViewById(R.id.buttonAddTask);
        addTask.setOnClickListener(v -> openTaskForm(null));

        completionFilter.setAdapter(spinnerAdapter(
                R.array.task_status_filters));
        sortOrder.setAdapter(spinnerAdapter(R.array.task_sort_options));
        completionFilter.setOnItemSelectedListener(new SimpleSelectionListener(position -> {
            selectedCompletion = position == 0 ? -1 : position == 1 ? 0 : 1;
            loadTasks();
        }));
        sortOrder.setOnItemSelectedListener(new SimpleSelectionListener(position -> {
            selectedSort = position == 1 ? "priority" : "dueDate";
            loadTasks();
        }));
        subjectFilter.setOnItemSelectedListener(new SimpleSelectionListener(position -> {
            if (position >= 0 && position < subjectIds.size()) {
                selectedSubjectId = subjectIds.get(position);
                loadTasks();
            }
        }));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim();
                loadTasks();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        loadSubjectFilters();
        loadTasks();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (taskRepository != null) {
            loadSubjectFilters();
            loadTasks();
        }
    }

    private ArrayAdapter<CharSequence> spinnerAdapter(int labels) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), labels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void loadSubjectFilters() {
        subjectRepository.getAllSubjects(subjects -> {
            if (!isAdded() || subjectFilter == null) return;
            List<String> labels = new ArrayList<>();
            subjectIds.clear();
            labels.add(getString(R.string.all_subjects));
            subjectIds.add(0);
            if (subjects != null) {
                for (Subject subject : subjects) {
                    labels.add(subject.getName());
                    subjectIds.add(subject.getId());
                }
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, labels);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            subjectFilter.setAdapter(adapter);
            int selectedPosition = subjectIds.indexOf(selectedSubjectId);
            subjectFilter.setSelection(Math.max(0, selectedPosition));
        });
    }

    private void loadTasks() {
        if (taskRepository == null || adapter == null) return;
        int currentRequest = ++requestId;
        taskRepository.getTasks(query, selectedCompletion, selectedSubjectId,
                selectedSort, new TaskRepository.ResultCallback<List<hu.studybuddy.app.data.entity.TaskWithSubject>>() {
                    @Override
                    public void onSuccess(List<hu.studybuddy.app.data.entity.TaskWithSubject> tasks) {
                        if (!isAdded() || adapter == null || currentRequest != requestId) return;
                        adapter.setTasks(tasks);
                        boolean empty = tasks == null || tasks.isEmpty();
                        emptyMessage.setVisibility(empty ? View.VISIBLE : View.GONE);
                        tasksList.setVisibility(empty ? View.GONE : View.VISIBLE);
                    }

                    @Override
                    public void onError(Exception exception) {
                        if (isAdded() && currentRequest == requestId) showError();
                    }
                });
    }

    private void openTaskForm(@Nullable Integer taskId) {
        TaskFormFragment fragment = new TaskFormFragment();
        if (taskId != null) {
            Bundle arguments = new Bundle();
            arguments.putInt(TaskFormFragment.ARG_TASK_ID, taskId);
            fragment.setArguments(arguments);
        }
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack("task_form")
                .commit();
    }

    private void showError() {
        if (isAdded()) {
            Toast.makeText(requireContext(), R.string.task_operation_error,
                    Toast.LENGTH_LONG).show();
        }
    }

    private interface SelectionAction {
        void onSelected(int position);
    }

    private static class SimpleSelectionListener
            implements android.widget.AdapterView.OnItemSelectedListener {
        private final SelectionAction action;
        SimpleSelectionListener(SelectionAction action) { this.action = action; }
        @Override public void onItemSelected(android.widget.AdapterView<?> parent,
                                              View view, int position, long id) {
            action.onSelected(position);
        }
        @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
    }
}
