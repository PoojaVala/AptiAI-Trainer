package com.example.aptiai_project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BookmarkAdapter extends RecyclerView.Adapter<BookmarkAdapter.ViewHolder> {

    private List<Bookmark> bookmarks;
    private OnBookmarkClickListener listener;

    public interface OnBookmarkClickListener {
        void onDeleteClick(int position);
        void onViewDetailsClick(Bookmark bookmark);
    }

    public BookmarkAdapter(List<Bookmark> bookmarks, OnBookmarkClickListener listener) {
        this.bookmarks = bookmarks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bookmark, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Bookmark bookmark = bookmarks.get(position);
        holder.tvCategory.setText(bookmark.getCategory());
        holder.tvQuestion.setText(bookmark.getQuestion());

        holder.btnRemove.setOnClickListener(v -> listener.onDeleteClick(position));
        holder.btnViewDetails.setOnClickListener(v -> listener.onViewDetailsClick(bookmark));
    }

    @Override
    public int getItemCount() {
        return bookmarks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvQuestion, btnViewDetails;
        View btnRemove;

        ViewHolder(View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}
