package com.saveetha.p2p;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PlatformAdapter extends RecyclerView.Adapter<PlatformAdapter.PlatformViewHolder> {
    private List<Platform> platformList;
    private OnPlatformClickListener listener;

    public interface OnPlatformClickListener {
        void onPlatformClick(String platformName);
    }

    public PlatformAdapter(List<Platform> platformList, OnPlatformClickListener listener) {
        this.platformList = platformList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlatformViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_platform, parent, false);
        return new PlatformViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlatformViewHolder holder, int position) {
        Platform platform = platformList.get(position);
        holder.platformNameTextView.setText(platform.getName());
        Log.d("PlatformAdapter", "Binding platform: " + platform.getName());
        holder.itemView.setOnClickListener(v -> {
            Log.d("PlatformAdapter", "Clicked platform: " + platform.getName());
            listener.onPlatformClick(platform.getName());
        });
    }

    @Override
    public int getItemCount() {
        return platformList.size();
    }

    static class PlatformViewHolder extends RecyclerView.ViewHolder {
        TextView platformNameTextView;

        PlatformViewHolder(@NonNull View itemView) {
            super(itemView);
            platformNameTextView = itemView.findViewById(R.id.platformNameTextView);
        }
    }
}