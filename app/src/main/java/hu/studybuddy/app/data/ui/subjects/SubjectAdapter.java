package hu.studybuddy.app.data.ui.subjects;

import android.view.LayoutInflater;
import android.view.View;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.Subject;
import java.util.ArrayList;
import java.util.List;

public class SubjectAdapter
        extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {
    private final List<Subject> subjects = new ArrayList<>();
    private OnSubjectClickListener onSubjectClickListener;
    public interface OnSubjectClickListener {
        void onSubjectClick(Subject subject);
    }
    public void setOnSubjectClickListener(
            OnSubjectClickListener listener) {
        this.onSubjectClickListener = listener;
    }
    public void setSubjects(List<Subject> newSubjects) {
        subjects.clear();
        if (newSubjects != null) {
            subjects.addAll(newSubjects);
        }
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(view);
    }
    @Override
    public void onBindViewHolder(
            @NonNull SubjectViewHolder holder, int position) {
        Subject subject = subjects.get(position);
        holder.nameTextView.setText(subject.getName());
        String teacher = subject.getTeacher();
        if (teacher == null || teacher.trim().isEmpty()) {
            holder.teacherTextView.setVisibility(View.GONE);
        } else {
            holder.teacherTextView.setVisibility(View.VISIBLE);
            holder.teacherTextView.setText(teacher);
        }
        String color = subject.getColor();
        try {
            if (color != null && !color.trim().isEmpty()) {
                holder.colorView.setBackgroundColor(
                        Color.parseColor(color.trim())
                );
            } else {
                holder.colorView.setBackgroundColor(
                        Color.parseColor("#5C8DCE")
                );
            }
        } catch (IllegalArgumentException e) {
            holder.colorView.setBackgroundColor(
                    Color.parseColor("#5C8DCE")
            );
        }
        holder.itemView.setOnClickListener(v -> {
            if (onSubjectClickListener != null) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    onSubjectClickListener.onSubjectClick(
                            subjects.get(currentPosition)
                    );
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }
    static class SubjectViewHolder extends RecyclerView.ViewHolder {
        final TextView nameTextView;
        final TextView teacherTextView;
        final View colorView;
        SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textSubjectName);
            teacherTextView = itemView.findViewById(R.id.textSubjectTeacher);
            colorView = itemView.findViewById(R.id.viewSubjectColor);
        }
    }

}