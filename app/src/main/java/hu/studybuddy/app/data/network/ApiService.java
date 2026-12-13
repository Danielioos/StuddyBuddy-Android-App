package hu.studybuddy.app.data.network;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    @GET("api/today")
    Call<List<QuoteResponse>> getDailyQuote();
}