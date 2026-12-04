package com.example.aptiai_project.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TriviaApiService {

    @GET("api.php")
    Call<TriviaModels.TriviaResponse> getQuestions(
            @Query("amount") int amount,
            @Query("type") String type
    );
}

