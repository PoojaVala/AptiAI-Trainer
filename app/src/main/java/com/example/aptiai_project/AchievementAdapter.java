package com.example.aptiai_project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.ViewHolder> {

    private final List<Achievement> achievements;

    public AchievementAdapter(List<Achievement> achievements) {
        this.achievements = achievements;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_achievement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achievement achievement = achievements.get(position);
        holder.tvTitle.setText(achievement.title);
        holder.tvDesc.setText(achievement.description);
        holder.imgBadge.setImageResource(achievement.iconRes);

        if (achievement.isUnlocked) {
            holder.itemView.setAlpha(1.0f);
            holder.imgBadge.setColorFilter(null);
        } else {
            holder.itemView.setAlpha(0.5f);
            // Gray scale or tinted for locked
            holder.imgBadge.setColorFilter(android.graphics.Color.GRAY, android.graphics.PorterDuff.Mode.SRC_IN);
        }
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBadge;
        TextView tvTitle, tvDesc;

        ViewHolder(View itemView) {
            super(itemView);
            imgBadge = itemView.findViewById(R.id.imgBadge);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDesc);
        }
    }
}
