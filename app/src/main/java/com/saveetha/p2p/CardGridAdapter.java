package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CardGridAdapter extends RecyclerView.Adapter<CardGridAdapter.CardViewHolder> {

    public interface OnCardClickListener {
        void onCardClick(AppConfig.CardItem card);
    }

    private final List<AppConfig.CardItem> items;
    private final OnCardClickListener listener;

    public CardGridAdapter(List<AppConfig.CardItem> items, OnCardClickListener listener) {
        this.items = new ArrayList<>(items);
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateItems(List<AppConfig.CardItem> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dashboard_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        AppConfig.CardItem item = items.get(position);
        holder.title.setText(item.name);
        holder.icon.setContentDescription(item.name);
        holder.icon.setImageResource(resolveDrawable(holder.itemView.getContext(), item.icon));
        holder.itemView.setOnClickListener(v -> listener.onCardClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @SuppressLint("DiscouragedApi")
    public static int resolveDrawable(Context context, String iconName) {
        if (iconName != null && !iconName.isEmpty()) {
            int resId = context.getResources().getIdentifier(
                    iconName, "drawable", context.getPackageName());
            if (resId != 0) {
                return resId;
            }
        }
        return R.drawable.saveethalogo;
    }

    public static class CardViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title;

        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.cardIcon);
            title = itemView.findViewById(R.id.cardTitle);
        }
    }
}
