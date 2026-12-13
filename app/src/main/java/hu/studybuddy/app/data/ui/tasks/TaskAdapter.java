package hu.studybuddy.app.data.ui.tasks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.Task;
import hu.studybuddy.app.data.entity.TaskWithSubject;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface Listener {
        void onTaskClick(Task task);
        void onCompletionChanged(Task task, boolean completed);
    }

    private final List<TaskWithSubject> tasks = new ArrayList<>();
    private Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setTasks(List<TaskWithSubject> newTasks) {
        tasks.clear();
        if (newTasks != null) {
            tasks.addAll(newTasks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskWithSubject item = tasks.get(position);
        Task task = item.task;
        holder.title.setText(task.getTitle());
        holder.subject.setText(item.subjectName);
        holder.dueDate.setText(holder.itemView.getContext().getString(
                R.string.task_due_date,
                DateFormat.getDateInstance(DateFormat.MEDIUM)
                        .format(task.getDueDate())));
        holder.priority.setText(priorityLabel(holder, task.getPriority()));
        holder.completed.setOnCheckedChangeListener(null);
        holder.completed.setChecked(task.isCompleted());
        holder.completed.setContentDescription(holder.itemView.getContext().getString(
                task.isCompleted() ? R.string.mark_incomplete : R.string.mark_complete));
        holder.completed.setOnCheckedChangeListener((button, checked) -> {
            if (listener != null) {
                listener.onCompletionChanged(task, checked);
            }
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
    }

    private String priorityLabel(TaskViewHolder holder, String priority) {
        if (Task.PRIORITY_HIGH.equals(priority)) {
            return holder.itemView.getContext().getString(R.string.priority_high);
        }
        if (Task.PRIORITY_LOW.equals(priority)) {
            return holder.itemView.getContext().getString(R.string.priority_low);
        }
        return holder.itemView.getContext().getString(R.string.priority_medium);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView subject;
        final TextView dueDate;
        final TextView priority;
        final CheckBox completed;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textTaskTitle);
            subject = itemView.findViewById(R.id.textTaskSubject);
            dueDate = itemView.findViewById(R.id.textTaskDueDate);
            priority = itemView.findViewById(R.id.textTaskPriority);
            completed = itemView.findViewById(R.id.checkTaskCompleted);
        }
    }
}
