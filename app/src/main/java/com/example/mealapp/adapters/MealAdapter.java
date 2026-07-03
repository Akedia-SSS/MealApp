package com.example.mealapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mealapp.R;
import com.example.mealapp.models.Meal;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter untuk menampilkan daftar Meal ke dalam RecyclerView.
 * Digunakan bersama oleh HomeActivity dan SearchActivity.
 */
public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private List<Meal> mealList = new ArrayList<>();
    private final OnItemClickListener listener;

    /**
     * Interface untuk menangani event klik pada item makanan.
     * Activity yang menggunakan adapter ini wajib mengimplementasikan interface ini.
     */
    public interface OnItemClickListener {
        void onItemClick(Meal meal);
    }

    public MealAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    /**
     * Mengganti seluruh data adapter dengan data baru,
     * lalu memberi tahu RecyclerView untuk refresh tampilan.
     */
    public void setMealList(List<Meal> newList) {
        this.mealList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = mealList.get(position);

        holder.tvMealName.setText(meal.getStrMeal());
        holder.tvMealCategory.setText(meal.getStrCategory());

        // Memuat gambar dari URL menggunakan Glide,
        // dengan placeholder saat loading & gambar error jika gagal.
        Glide.with(holder.itemView.getContext())
                .load(meal.getStrMealThumb())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(holder.imgMealThumb);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(meal);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mealList.size();
    }

    /**
     * ViewHolder menampung reference ke view-view di dalam item_meal.xml
     * agar tidak perlu memanggil findViewById() berulang kali (efisiensi).
     */
    static class MealViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMealThumb;
        TextView tvMealName;
        TextView tvMealCategory;

        MealViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMealThumb = itemView.findViewById(R.id.imgMealThumb);
            tvMealName = itemView.findViewById(R.id.tvMealName);
            tvMealCategory = itemView.findViewById(R.id.tvMealCategory);
        }
    }
}
