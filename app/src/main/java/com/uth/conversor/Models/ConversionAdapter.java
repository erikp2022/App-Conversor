package com.uth.conversor.Models;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uth.conversor.R;

import java.util.List;

public class ConversionAdapter extends RecyclerView.Adapter<ConversionAdapter.ConversionViewHolder> {

    private List<Conversion> conversionList;
    private OnFavoriteClickListener favoriteClickListener;

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Conversion conversion, int position);
    }

    public ConversionAdapter(List<Conversion> conversionList, OnFavoriteClickListener favoriteClickListener) {
        this.conversionList = conversionList;
        this.favoriteClickListener = favoriteClickListener;
    }

    @NonNull
    @Override
    public ConversionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversion, parent, false);
        return new ConversionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversionViewHolder holder, int position) {
        Conversion conversion = conversionList.get(position);

        String formula = String.format("%.2f %s ➔ %.2f %s",
                conversion.getAmount(), conversion.getFromCode(),
                conversion.getResult(), conversion.getToCode());

        holder.tvFormula.setText(formula);
        holder.tvDate.setText(conversion.getDate());

        // Cambiar el icono si es favorito o no
        if (conversion.getIsFavorite() == 1) {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            holder.ivFavorite.setImageResource(android.R.drawable.btn_star_big_off);
        }

        holder.ivFavorite.setOnClickListener(v -> {
            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(conversion, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return conversionList.size();
    }

    public static class ConversionViewHolder extends RecyclerView.ViewHolder {
        TextView tvFormula, tvDate;
        ImageView ivFavorite;

        public ConversionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFormula = itemView.findViewById(R.id.itemTvFormula);
            tvDate = itemView.findViewById(R.id.itemTvDate);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}