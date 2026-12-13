package hu.studybuddy.app.data.ui.statistics;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.TaskStatistics;
import hu.studybuddy.app.data.repository.TaskRepository;

public class StatisticsFragment extends Fragment {

    private TaskRepository taskRepository;
    private TextView totalTasks;
    private TextView completedTasks;
    private TextView remainingTasks;
    private TextView completionRate;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        taskRepository = new TaskRepository(requireContext());
        totalTasks = view.findViewById(R.id.textStatisticsTotal);
        completedTasks = view.findViewById(R.id.textStatisticsCompleted);
        remainingTasks = view.findViewById(R.id.textStatisticsRemaining);
        completionRate = view.findViewById(R.id.textStatisticsRate);
        progressBar = view.findViewById(R.id.progressStatistics);
        loadStatistics();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (taskRepository != null) loadStatistics();
    }

    private void loadStatistics() {
        taskRepository.getStatistics(new TaskRepository.ResultCallback<TaskStatistics>() {
            @Override
            public void onSuccess(TaskStatistics statistics) {
                if (!isAdded() || totalTasks == null) return;
                totalTasks.setText(String.valueOf(statistics.getTotal()));
                completedTasks.setText(String.valueOf(statistics.getCompleted()));
                remainingTasks.setText(String.valueOf(statistics.getRemaining()));
                completionRate.setText(getString(R.string.statistics_percent,
                        statistics.getCompletionPercent()));
                progressBar.setProgress(statistics.getCompletionPercent());
            }

            @Override
            public void onError(Exception exception) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), R.string.task_operation_error,
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
