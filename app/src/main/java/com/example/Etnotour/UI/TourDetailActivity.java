package com.example.Etnotour.UI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.Etnotour.Adapter.PhotoPagerAdapter;
import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.model.Tour;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;
import com.example.Etnotour.notifications.NotificationUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TourDetailActivity extends AppCompatActivity {

    private TextView textDestination, textPrice, textDates, textDescription;
    private Button buttonBook, buttonBack;
    private Tour tour;

    private ViewPager2 viewPager; // свайпер для фото

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tour_detail);

        // 🔹 Получаем UI элементы
        viewPager = findViewById(R.id.viewPagerTour);
        textDestination = findViewById(R.id.textDestinationDetail);
        textPrice = findViewById(R.id.textPriceDetail);
        textDates = findViewById(R.id.textDates);
        textDescription = findViewById(R.id.textDescription);
        buttonBook = findViewById(R.id.buttonBook);
        buttonBack = findViewById(R.id.buttonBack);

        // 🔹 Получаем объект тура
        tour = (Tour) getIntent().getSerializableExtra("tour");

        if (tour != null) {
            textDestination.setText(tour.getTitle());
            textPrice.setText("💸 " + tour.getPrice() + " ₽");
            textDates.setText("📅 " + tour.getStartDate() + " - " + tour.getEndDate());
            textDescription.setText(tour.getDescription());

            // ===============================
            // ✅ УСТАНАВЛИВАЕМ ВСЕ ФОТО В SWIPER
            // ===============================
            List<Object> images = new ArrayList<>();

            if (tour.getImageUrls() != null && !tour.getImageUrls().isEmpty()) {
                images.addAll(tour.getImageUrls()); // URL картинок
            }

            if (images.isEmpty()) {
                images.add(R.drawable.ic_mountain); // если нет фото
            }

            PhotoPagerAdapter adapter = new PhotoPagerAdapter(this, images);
            viewPager.setAdapter(adapter);
        }

        // Анимации
        buttonBook.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));

        buttonBook.setOnClickListener(v -> makeBooking());
        buttonBack.setOnClickListener(v -> onBackPressed());
    }

    private void makeBooking() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        Booking booking = new Booking();
        booking.setUser(new User(userId));
        booking.setTour(tour);
        booking.setStatus("ожидает подтверждения");

        String formattedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        booking.setBookedAt(formattedDate);

        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.createBooking(booking).enqueue(new Callback<Booking>() {
            @Override
            public void onResponse(Call<Booking> call, Response<Booking> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TourDetailActivity.this, "✅ Тур успешно забронирован!", Toast.LENGTH_LONG).show();
                    scheduleReminderForTour();
                } else {
                    Toast.makeText(TourDetailActivity.this, "Ошибка при бронировании (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Booking> call, Throwable t) {
                Toast.makeText(TourDetailActivity.this, "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void scheduleReminderForTour() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date startDate = sdf.parse(tour.getStartDate());

            Calendar reminderCal = Calendar.getInstance();
            reminderCal.setTime(startDate);
            reminderCal.add(Calendar.DAY_OF_YEAR, -1);
            reminderCal.set(Calendar.HOUR_OF_DAY, 9);
            reminderCal.set(Calendar.MINUTE, 0);
            reminderCal.set(Calendar.SECOND, 0);

            NotificationUtils.scheduleTourReminder(
                    this,
                    tour.getTitle(),
                    reminderCal
            );

            Toast.makeText(this, "🔔 Напоминание установлено за день до начала тура", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при установке напоминания", Toast.LENGTH_SHORT).show();
        }
    }
}
