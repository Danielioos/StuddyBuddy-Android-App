package hu.studybuddy.app.data.ui.subjects;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import hu.studybuddy.app.R;
import hu.studybuddy.app.data.repository.SubjectRepository;

public class SubjectsFragment extends Fragment {
    private SubjectAdapter subjectAdapter;
    private SubjectRepository subjectRepository;
    private int searchRequestId = 0;
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(
                R.layout.fragment_subjects,
                container,
                false
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        if (subjectRepository != null && subjectAdapter != null) {
            if (currentSearchQuery.isEmpty()) {
                loadSubjects();
            } else {
                searchSubjects(currentSearchQuery);
            }
        }
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button buttonAddSubject =
                view.findViewById(R.id.buttonAddSubject);
        buttonAddSubject.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new SubjectFormFragment())
                    .addToBackStack(null)
                    .commit();
        });
        EditText editSearchSubject =
                view.findViewById(R.id.editSearchSubject);
        RecyclerView recyclerView =
                view.findViewById(R.id.recyclerSubjects);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        subjectAdapter = new SubjectAdapter();

        subjectAdapter.setOnSubjectClickListener(subject -> {
            Bundle args = new Bundle();
            args.putInt("subject_id", subject.getId());
            SubjectFormFragment fragment = new SubjectFormFragment();
            fragment.setArguments(args);
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit();
        });
        recyclerView.setAdapter(subjectAdapter);
        subjectRepository =
                new SubjectRepository(requireContext());
        editSearchSubject.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                currentSearchQuery = s.toString().trim();
                searchSubjects(currentSearchQuery);
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        loadSubjects();
    }

    private void loadSubjects() {
        int requestId = ++searchRequestId;
        subjectRepository.getAllSubjects(subjects -> {
            if (!isAdded()
                    || subjectAdapter == null
                    || requestId != searchRequestId) {
                return;
            }
            subjectAdapter.setSubjects(subjects);
        });
    }

    private void searchSubjects(String query) {
        int requestId = ++searchRequestId;
        subjectRepository.searchSubjects(query, subjects -> {
            if (!isAdded()
                    || subjectAdapter == null
                    || requestId != searchRequestId) {
                return;
            }
            subjectAdapter.setSubjects(subjects);
        });
    }
}
