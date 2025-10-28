package com.alfanos.elbeqala;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class RetrofitClient {

    static String ip = "10.66.206.225";
    private static final String BASE_URL = "http://" + ip + ":5000/";

    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if(retrofit == null)
            retrofit = new Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(GsonConverterFactory.create()).build();

        return retrofit;
    }

}
