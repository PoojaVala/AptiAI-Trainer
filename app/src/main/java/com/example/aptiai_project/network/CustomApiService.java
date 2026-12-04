package com.example.aptiai_project.network;

import com.example.aptiai_project.Question;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface CustomApiService {
    @GET("questions/{topic}")
    Call<List<Question>> getQuestions(@Path("topic") String topic);

    @POST("save-progress")
    Call<Void> saveProgress(@Body UserProgress progress);

    @GET("get-progress/{email}")
    Call<List<UserProgress>> getProgress(@Path("email") String email);
}
