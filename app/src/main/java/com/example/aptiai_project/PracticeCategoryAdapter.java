package com.example.aptiai_project;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PracticeCategoryAdapter extends RecyclerView.Adapter<PracticeCategoryAdapter.VH> {

    public interface OnCategoryClick {
        void onClick(PracticeCategoryItem item);
    }

    private final List<PracticeCategoryItem> items;
    private final OnCategoryClick onClick;

    public PracticeCategoryAdapter(List<PracticeCategoryItem> items, OnCategoryClick onClick) {
        this.items = items;
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_practice_category, parent, false);
        return new VH(v);
    }

    private boolean showCount = true;

    public void setShowCount(boolean showCount) {
        this.showCount = showCount;
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        PracticeCategoryItem item = items.get(position);
        holder.icon.setImageResource(item.iconRes);
        holder.title.setText(item.title);
        
        if (showCount) {
            holder.count.setVisibility(View.VISIBLE);
            holder.count.setText(item.topicCount + " topics");
        } else {
            holder.count.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> onClick.onClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title;
        final TextView count;

        VH(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.imgIcon);
            title = itemView.findViewById(R.id.txtTitle);
            count = itemView.findViewById(R.id.txtCount);
        }
    }
}

