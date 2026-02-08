package com.example.sprint1.model;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Gemini {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    private static final String API_KEY = "AIzaSyBF94rL8dzvy21Fa5gxEyXeX-SSDTmOssE";

    private final GeminiService service;

    public Gemini() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        service = retrofit.create(GeminiService.class);
    }

    public Call<GeminiResponse> generate(String prompt) {
        return service.generateContent(API_KEY, new GeminiRequest(prompt));
    }
}