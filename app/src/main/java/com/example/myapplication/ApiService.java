package com.example.myapplication;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/users")
    Call<UserResponse> registerUser(@Body User user);
    @GET("api/users/{phone}")
    Call<User> getUserByPhone(@Path("phone") String phone);
    @POST("api/transfer")
    Call<UserResponse> transferMoney(@Body java.util.Map<String, Object> transferData);

    @GET("api/transactions/{phone}")
    Call<List<Transaction>> getTransactions(@Path("phone") String phone);
}