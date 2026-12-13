package hu.studybuddy.app;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import hu.studybuddy.app.R;
import hu.studybuddy.app.data.ui.home.HomeFragment;
import hu.studybuddy.app.data.ui.statistics.StatisticsFragment;
import hu.studybuddy.app.data.ui.subjects.SubjectsFragment;
import hu.studybuddy.app.data.ui.tasks.TasksFragment;

public class MainActivity extends AppCompatActivity {
    private static final String STATE_DESTINATION = "selected_destination";
    private int selectedDestination = R.id.navHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });
        BottomNavigationView navigation = findViewById(R.id.bottomNavigation);
        if (savedInstanceState != null) {
            selectedDestination = savedInstanceState.getInt(
                    STATE_DESTINATION, R.id.navHome);
        }
        navigation.setSelectedItemId(selectedDestination);
        navigation.setOnItemSelectedListener(item -> {
            selectedDestination = item.getItemId();
            return showDestination(selectedDestination);
        });
        if (savedInstanceState == null) showDestination(selectedDestination);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(STATE_DESTINATION, selectedDestination);
        super.onSaveInstanceState(outState);
    }

    private boolean showDestination(int destinationId) {
        androidx.fragment.app.Fragment fragment;
        if (destinationId == R.id.navSubjects) {
            fragment = new SubjectsFragment();
        } else if (destinationId == R.id.navTasks) {
            fragment = new TasksFragment();
        } else if (destinationId == R.id.navStatistics) {
            fragment = new StatisticsFragment();
        } else {
            fragment = new HomeFragment();
        }
        getSupportFragmentManager().popBackStackImmediate(
                null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
        return true;
    }
}
