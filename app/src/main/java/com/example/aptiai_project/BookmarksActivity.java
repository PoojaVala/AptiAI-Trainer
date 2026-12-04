package com.example.aptiai_project;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class BookmarksActivity extends AppCompatActivity {

    private RecyclerView rvBookmarks;
    private BookmarkAdapter adapter;
    private List<Bookmark> bookmarkList;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmarks);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvBookmarks = findViewById(R.id.rvBookmarks);
        emptyState = findViewById(R.id.emptyState);

        setupRecyclerView();
        loadBookmarks();
    }

    private void setupRecyclerView() {
        bookmarkList = new ArrayList<>();
        adapter = new BookmarkAdapter(bookmarkList, new BookmarkAdapter.OnBookmarkClickListener() {
            @Override
            public void onDeleteClick(int position) {
                bookmarkList.remove(position);
                adapter.notifyItemRemoved(position);
                saveBookmarksToPrefs();
                checkEmptyState();
                Toast.makeText(BookmarksActivity.this, "Bookmark removed", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onViewDetailsClick(Bookmark bookmark) {
                androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(BookmarksActivity.this);
                builder.setTitle(bookmark.getCategory());
                builder.setMessage(bookmark.getQuestion() + "\n\n" + bookmark.getSolution());
                builder.setPositiveButton("Close", null);
                builder.show();
            }
        });

        rvBookmarks.setLayoutManager(new LinearLayoutManager(this));
        rvBookmarks.setAdapter(adapter);
    }

    private void loadBookmarks() {
        android.content.SharedPreferences prefs = getSharedPreferences("bookmarks_prefs", MODE_PRIVATE);
        String json = prefs.getString("bookmarks_list", "[]");
        com.google.gson.Gson gson = new com.google.gson.Gson();
        java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<List<Bookmark>>(){}.getType();
        List<Bookmark> list = gson.fromJson(json, type);

        bookmarkList.clear();
        bookmarkList.addAll(list);
        
        adapter.notifyDataSetChanged();
        checkEmptyState();
    }

    private void saveBookmarksToPrefs() {
        android.content.SharedPreferences prefs = getSharedPreferences("bookmarks_prefs", MODE_PRIVATE);
        com.google.gson.Gson gson = new com.google.gson.Gson();
        prefs.edit().putString("bookmarks_list", gson.toJson(bookmarkList)).apply();
    }

    private void checkEmptyState() {
        if (bookmarkList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvBookmarks.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvBookmarks.setVisibility(View.VISIBLE);
        }
    }
}
