package com.example.Etnotour.Adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Etnotour.R;

import java.util.ArrayList;
import java.util.List;

public class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.PhotoViewHolder> {

    private final List<Object> photos; // Uri или String URL
    private final Context context;

    public PhotoPagerAdapter(Context ctx, List<Object> photos) {
        this.context = ctx;
        this.photos = photos != null ? photos : new ArrayList<>();
    }

    // ОБНОВЛЕНИЕ ФОТО
    public void updatePhotos(List<Object> newPhotos) {
        photos.clear();
        photos.addAll(newPhotos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_pager_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        Object obj = photos.get(position);

        if (obj instanceof Uri) {
            Glide.with(context).load((Uri) obj).into(holder.imageView);
        } else {
            String url = obj.toString();
            if (!url.startsWith("http"))
                url = "https://obdulia-unepicurean-nonimitatively.ngrok-free.dev" + url;

            Glide.with(context).load(url).into(holder.imageView);
        }
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.pagerImage);
        }
    }
}
