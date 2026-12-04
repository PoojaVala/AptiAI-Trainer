package com.example.aptiai_project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VaultAdapter extends RecyclerView.Adapter<VaultAdapter.VaultViewHolder> {

    private List<VaultDatabaseHelper.VaultTopicData> topicList;
    private OnTopicClickListener listener;

    public interface OnTopicClickListener {
        void onTopicClick(VaultDatabaseHelper.VaultTopicData topic);
    }

    public VaultAdapter(List<VaultDatabaseHelper.VaultTopicData> topicList, OnTopicClickListener listener) {
        this.topicList = topicList;
        this.listener = listener;
    }

    public void setTopicList(List<VaultDatabaseHelper.VaultTopicData> topicList) {
        this.topicList = topicList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VaultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new VaultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaultViewHolder holder, int position) {
        VaultDatabaseHelper.VaultTopicData topic = topicList.get(position);
        holder.tvTitle.setText(topic.title);
        holder.itemView.setOnClickListener(v -> listener.onTopicClick(topic));
    }

    @Override
    public int getItemCount() {
        return topicList.size();
    }

    static class VaultViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;

        public VaultViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(android.R.id.text1);
            tvTitle.setPadding(16, 32, 16, 32);
        }
    }
}
