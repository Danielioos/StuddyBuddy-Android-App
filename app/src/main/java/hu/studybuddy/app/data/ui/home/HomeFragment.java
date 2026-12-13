package hu.studybuddy.app.data.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import hu.studybuddy.app.R;
import hu.studybuddy.app.data.entity.TaskDashboardData;
import hu.studybuddy.app.data.entity.TaskWithSubject;
import hu.studybuddy.app.data.network.QuoteResponse;
import hu.studybuddy.app.data.network.RetrofitClient;
import hu.studybuddy.app.data.repository.TaskRepository;
import hu.studybuddy.app.data.ui.tasks.TaskFormFragment;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {
    private TextView textQuote;
    private TextView textQuoteAuthor;
    private TextView textTodayTaskCount;
    private TextView textCompletionRate;
    private TextView textUpcomingTasks;
    private Call<List<QuoteResponse>> quoteCall;
    private TaskRepository taskRepository;

    public HomeFragment() {
    }
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(
                R.layout.fragment_home,
                container,
                false
        );
        textQuote = view.findViewById(R.id.textQuote);
        textQuoteAuthor = view.findViewById(R.id.textQuoteAuthor);
        textTodayTaskCount = view.findViewById(R.id.textHomeTodayCount);
        textCompletionRate = view.findViewById(R.id.textHomeCompletionRate);
        textUpcomingTasks = view.findViewById(R.id.textHomeUpcomingTasks);
        taskRepository = new TaskRepository(requireContext());
        view.findViewById(R.id.buttonHomeAddTask).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new TaskFormFragment())
                        .addToBackStack("task_form")
                        .commit());
        showFallbackQuote();
        loadDailyQuote();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (taskRepository != null && textTodayTaskCount != null) {
            loadDashboardData();
        }
    }

    private void loadDashboardData() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.DAY_OF_YEAR, 1);
        taskRepository.getDashboardData(start.getTimeInMillis(), end.getTimeInMillis(),
                new TaskRepository.ResultCallback<TaskDashboardData>() {
                    @Override
                    public void onSuccess(TaskDashboardData data) {
                        if (!isAdded() || textTodayTaskCount == null) return;
                        textTodayTaskCount.setText(String.valueOf(data.getTodayCount()));
                        textCompletionRate.setText(getString(R.string.completion_percent,
                                data.getStatistics().getCompletionPercent()));
                        List<TaskWithSubject> upcoming = data.getUpcomingTasks();
                        if (upcoming == null || upcoming.isEmpty()) {
                            textUpcomingTasks.setText(R.string.no_upcoming_tasks);
                            return;
                        }
                        StringBuilder lines = new StringBuilder();
                        for (TaskWithSubject item : upcoming) {
                            if (lines.length() > 0) lines.append('\n');
                            String date = DateFormat.getDateInstance(DateFormat.MEDIUM)
                                    .format(item.task.getDueDate());
                            lines.append(getString(R.string.home_upcoming_item,
                                    item.task.getTitle(), item.subjectName, date));
                        }
                        textUpcomingTasks.setText(lines.toString());
                    }

                    @Override
                    public void onError(Exception exception) {
                        if (!isAdded() || textTodayTaskCount == null) return;
                        textTodayTaskCount.setText("0");
                        textCompletionRate.setText(getString(R.string.completion_percent, 0));
                        textUpcomingTasks.setText(R.string.no_upcoming_tasks);
                    }
                });
    }

    private void showFallbackQuote() {
        if (textQuote != null && textQuoteAuthor != null) {
            textQuote.setText(R.string.fallback_quote);
            textQuoteAuthor.setText(R.string.fallback_author);
        }
    }

    private void loadDailyQuote() {
        quoteCall = RetrofitClient.getApiService()
                .getDailyQuote();

        quoteCall.enqueue(new Callback<List<QuoteResponse>>() {
            @Override
            public void onResponse(
                    Call<List<QuoteResponse>> call,
                    Response<List<QuoteResponse>> response) {
                if (!isAdded()
                        || textQuote == null
                        || textQuoteAuthor == null) {
                    return;
                }
                if (response.isSuccessful()
                        && response.body() != null
                        && !response.body().isEmpty()) {

                    QuoteResponse quote = response.body().get(0);

                    if (quote.getQuote() != null
                            && !quote.getQuote().trim().isEmpty()) {
                        textQuote.setText(quote.getQuote());

                        String author = quote.getAuthor();

                        if (author != null && !author.trim().isEmpty()) {
                            textQuoteAuthor.setText("– " + author);
                        } else {
                            textQuoteAuthor.setText("");
                        }
                    }
                }
            }

            @Override
            public void onFailure(
                    Call<List<QuoteResponse>> call,
                    Throwable t) {
                if (!isAdded()) {
                    return;
                }
                showFallbackQuote();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (quoteCall != null) {
            quoteCall.cancel();
        }
        textQuote = null;
        textQuoteAuthor = null;
        textTodayTaskCount = null;
        textCompletionRate = null;
        textUpcomingTasks = null;
    }
}
