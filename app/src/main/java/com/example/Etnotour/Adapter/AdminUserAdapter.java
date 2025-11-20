package com.example.Etnotour.Adapter;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Etnotour.R;
import com.example.Etnotour.model.User;
import com.example.Etnotour.network.ApiService;
import com.example.Etnotour.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    private List<User> userList;

    public AdminUserAdapter(List<User> userList) {
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        holder.textName.setText(user.getFullName() != null ? user.getFullName() : "Без имени");
        holder.textEmail.setText(user.getEmail());
        holder.textPhone.setText(user.getPhone() != null ? user.getPhone() : "—");
        holder.textRole.setText("Роль: " + (user.getRole() != null ? user.getRole() : "USER"));

        holder.btnDelete.setOnClickListener(v -> confirmDelete(holder, user, position));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    private void confirmDelete(UserViewHolder holder, User user, int position) {
        new AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Удалить пользователя?")
                .setMessage("Вы уверены, что хотите удалить пользователя: " + user.getEmail() + "?")
                .setPositiveButton("Да", (dialog, which) -> deleteUser(holder, user, position))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteUser(UserViewHolder holder, User user, int position) {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);
        api.deleteUser(user.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    userList.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(holder.itemView.getContext(), "Пользователь удалён", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(holder.itemView.getContext(), "Ошибка при удалении", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(holder.itemView.getContext(), "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textEmail, textPhone, textRole;
        ImageButton btnDelete;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textUserName);
            textEmail = itemView.findViewById(R.id.textUserEmail);
            textPhone = itemView.findViewById(R.id.textUserPhone);
            textRole = new TextView(itemView.getContext());
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}
