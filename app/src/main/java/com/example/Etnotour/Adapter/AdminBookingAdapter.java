package com.example.Etnotour.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.Booking;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.BookingViewHolder> {

    private final List<Booking> bookingList;

    public AdminBookingAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        // ✅ Безопасное получение данных
        String userInfo = (booking.getUser() != null)
                ? booking.getUser().getEmail()
                : "Неизвестный пользователь";

        String tourInfo = (booking.getTour() != null)
                ? booking.getTour().getTitle()
                : "Неизвестный тур";

        holder.textUser.setText("Пользователь: " + userInfo);
        holder.textTour.setText("Тур: " + tourInfo);
        holder.textDate.setText("Дата: " + booking.getBookedAt());
        holder.textStatus.setText("Статус: " + booking.getStatus());

        holder.btnConfirm.setOnClickListener(v -> updateStatus(holder, booking, "подтверждено"));
        holder.btnDelete.setOnClickListener(v -> deleteBooking(holder, booking, position));
    }

    // ✅ Обновление статуса с мгновенным изменением на экране
    private void updateStatus(BookingViewHolder holder, Booking booking, String newStatus) {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.updateBookingStatus(booking.getId(), newStatus).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    booking.setStatus(newStatus);
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        notifyItemChanged(pos);
                    }
                    Toast.makeText(holder.itemView.getContext(), "Статус обновлён", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(holder.itemView.getContext(),
                            "Ошибка обновления (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(holder.itemView.getContext(),
                        "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ✅ Удаление бронирования с обновлением списка
    private void deleteBooking(BookingViewHolder holder, Booking booking, int position) {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.deleteBooking(booking.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    bookingList.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(holder.itemView.getContext(), "Удалено", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(holder.itemView.getContext(),
                            "Ошибка удаления (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(holder.itemView.getContext(),
                        "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView textUser, textTour, textDate, textStatus;
        Button btnConfirm, btnDelete;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textUser = itemView.findViewById(R.id.textBookingUser);
            textTour = itemView.findViewById(R.id.textBookingTour);
            textDate = itemView.findViewById(R.id.textBookingDate);
            textStatus = itemView.findViewById(R.id.textBookingStatus);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnDelete = itemView.findViewById(R.id.btnDeleteBooking);
        }
    }
}
