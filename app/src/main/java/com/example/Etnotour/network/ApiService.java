package com.example.Etnotour.network;

import com.example.Etnotour.model.Booking;
import com.example.Etnotour.model.LoginResponse;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.model.User;
import com.example.Etnotour.model.LoginRequest;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("/api/tours")
    Call<List<Tour>> getTours();
    @POST("/api/users/register")
    Call<Void> registerUser(@Body User user);

    @Multipart
    @POST("/api/tours/{id}/upload")
    Call<Map<String, String>> uploadTourPhoto(
            @Path("id") Long id,
            @Part MultipartBody.Part file
    );
    @DELETE("/api/tours/{id}/photos")
    Call<Void> deleteAllTourPhotos(@Path("id") Long id);
    @POST("/api/users/login")
    Call<User> login(@Body User user);
    @GET("/api/users/{id}")
    Call<User> getUserById(@Path("id") long id);

    @PUT("/api/users/{id}/password")
    Call<Void> updatePassword(@Path("id") long id, @Query("newPassword") String newPassword);
    @GET("users/byEmail")
    Call<User> getUserByEmail(@Query("email") String email);

    @PUT("users/updatePassword")
    Call<Void> updatePassword(@Query("email") String email, @Query("newPassword") String newPassword);
    @DELETE("/api/tours/{id}")
    Call<Void> deleteTour(@Path("id") Long id);
    @POST("/api/tours")
    Call<Tour> createTour(@Body Tour tour);
    @PUT("/api/tours/{id}")
    Call<Tour> updateTour(@Path("id") Long id, @Body Tour tour);
    @GET("/api/users/all")
    Call<List<User>> getAllUsers();

    @DELETE("/api/users/{id}")
    Call<Void> deleteUser(@Path("id") Long id);
    @GET("/api/bookings")
    Call<List<Booking>> getBookings();

    @GET("/api/bookings")
    Call<List<Booking>> getAllBookings();

    // ✅ Создать бронирование (для пользователя)
    @POST("/api/bookings")
    Call<Booking> createBooking(@Body Booking booking);

    // ✅ Обновить статус бронирования
    @PUT("/api/bookings/{id}/status")
    Call<Void> updateBookingStatus(@Path("id") Long id, @Query("status") String status);

    @DELETE("/api/bookings/{id}")
    Call<Void> deleteBooking(@Path("id") Long id);

    @GET("/api/bookings/user/{userId}")
    Call<List<Booking>> getBookingsByUser(@Path("userId") long userId);
}