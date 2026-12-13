package hu.studybuddy.app.data.ui.subjects;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.Subject;
import hu.studybuddy.app.data.repository.SubjectRepository;

public class SubjectFormFragment extends Fragment {

    private EditText editSubjectName;
    private EditText editSubjectTeacher;
    private RadioGroup radioGroupSubjectColor;
    private SubjectRepository subjectRepository;
    private int subjectId = -1;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_subject_form,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        editSubjectName = view.findViewById(R.id.editSubjectName);
        editSubjectTeacher = view.findViewById(R.id.editSubjectTeacher);

        radioGroupSubjectColor =
                view.findViewById(R.id.radioGroupSubjectColor);

        Button buttonSaveSubject =
                view.findViewById(R.id.buttonSaveSubject);

        Button buttonDeleteSubject =
                view.findViewById(R.id.buttonDeleteSubject);

        subjectRepository =
                new SubjectRepository(requireContext());

        buttonDeleteSubject.setOnClickListener(v -> {
            if (subjectId == -1) {
                return;
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.delete_subject_title)
                    .setMessage(R.string.delete_confirmation)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        subjectRepository.getSubjectById(
                                subjectId,
                                subject -> {
                                    if (!isAdded() || subject == null) {
                                        return;
                                    }

                                    deleteSubject(subject);
                                }
                        );
                    })
                    .show();
        });

        buttonSaveSubject.setOnClickListener(v -> saveSubject());

        Bundle args = getArguments();

        if (args != null && args.containsKey("subject_id")) {
            subjectId = args.getInt("subject_id");
            buttonDeleteSubject.setVisibility(View.VISIBLE);
            loadSubjectForEditing();
        }
    }

    private String getSelectedColor() {
        int selectedId = radioGroupSubjectColor.getCheckedRadioButtonId();
        if (selectedId == R.id.colorGreen) {
            return "#62A88F";
        } else if (selectedId == R.id.colorRed) {
            return "#D982A5";
        } else if (selectedId == R.id.colorPurple) {
            return "#9575CD";
        } else if (selectedId == R.id.colorOrange) {
            return "#E6A15C";
        }
        return "#5C8DCE";
    }

    private void selectColor(String color) {
        if ("#62A88F".equalsIgnoreCase(color)) {
            radioGroupSubjectColor.check(R.id.colorGreen);
        } else if ("#D982A5".equalsIgnoreCase(color)) {
            radioGroupSubjectColor.check(R.id.colorRed);
        } else if ("#9575CD".equalsIgnoreCase(color)) {
            radioGroupSubjectColor.check(R.id.colorPurple);
        } else if ("#E6A15C".equalsIgnoreCase(color)) {
            radioGroupSubjectColor.check(R.id.colorOrange);
        } else {
            radioGroupSubjectColor.check(R.id.colorBlue);
        }
    }

    private void returnToSubjectList() {
        if (!isAdded()) {
            return;
        }

        requireActivity()
                .getSupportFragmentManager()
                .popBackStack();
    }

    private void saveSubject() {
        String name = editSubjectName.getText().toString().trim();
        String teacher = editSubjectTeacher.getText().toString().trim();
        String color = getSelectedColor();
        if (TextUtils.isEmpty(name)) {
            editSubjectName.setError(
                    getString(R.string.error_empty_subject_name)
            );
            editSubjectName.requestFocus();
            return;
        }

        Subject subject = new Subject(name, teacher, color);

        SubjectRepository.OperationCallback callback =
                new SubjectRepository.OperationCallback() {

                    @Override
                    public void onSuccess() {
                        if (!isAdded()) {
                            return;
                        }
                        String message = subjectId != -1
                                ? getString(R.string.subject_updated)
                                : getString(R.string.subject_saved);
                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_SHORT
                        ).show();
                        returnToSubjectList();
                    }

                    @Override
                    public void onError(Exception exception) {
                        exception.printStackTrace();
                        if (!isAdded()) {
                            return;
                        }
                        Toast.makeText(
                                requireContext(),
                                R.string.save_subject_error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                };
        if (subjectId != -1) {
            subject.setId(subjectId);
            subjectRepository.update(subject, callback);
        } else {
            subjectRepository.insert(subject, callback);
        }
    }

    private void deleteSubject(Subject subject) {
        if (subject == null) {
            return;
        }
        subjectRepository.delete(
                subject,
                new SubjectRepository.OperationCallback() {
                    @Override
                    public void onSuccess() {
                        if (!isAdded()) {
                            return;
                        }
                        Toast.makeText(
                                requireContext(),
                                R.string.subject_delete_success,
                                Toast.LENGTH_SHORT
                        ).show();
                        returnToSubjectList();
                    }

                    @Override
                    public void onError(Exception exception) {
                        exception.printStackTrace();
                        if (!isAdded()) {
                            return;
                        }
                        Toast.makeText(
                                requireContext(),
                                R.string.delete_subject_error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
    private void loadSubjectForEditing() {
        subjectRepository.getSubjectById(subjectId, subject -> {
            if (!isAdded() || subject == null) {
                return;
            }
            editSubjectName.setText(subject.getName());
            editSubjectTeacher.setText(subject.getTeacher());
            selectColor(subject.getColor());
        });
    }
}