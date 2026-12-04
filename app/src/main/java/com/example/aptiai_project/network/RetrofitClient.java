package com.example.aptiai_project.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://opentdb.com/";
    private static Retrofit retrofit;

    public static TriviaApiService triviaApi() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(TriviaApiService.class);
    }

    public static CustomApiService customApi(String customBaseUrl) {
        return new Retrofit.Builder()
                .baseUrl(customBaseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(CustomApiService.class);
    }
}

