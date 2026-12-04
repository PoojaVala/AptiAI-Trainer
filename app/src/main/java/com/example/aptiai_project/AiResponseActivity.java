package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class AiResponseActivity extends AppCompatActivity {

    private EditText edtSearch;
    private RecyclerView rvVaultContent;
    private NestedScrollView detailView;
    private ChipGroup chipGroupCategories;
    private TextView tvToolbarTitle, tvTopicTitle, tvConcepts, tvFormulas, tvExamples, tvShortcuts;
    private ImageButton btnBackToList;

    private VaultAdapter adapter;
    private VaultDatabaseHelper dbHelper;
    private String currentCategory = "Quantitative Aptitude";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_response);

        dbHelper = new VaultDatabaseHelper(this);

        // Initialize Views
        edtSearch = findViewById(R.id.edtSearch);
        rvVaultContent = findViewById(R.id.rvVaultContent);
        detailView = findViewById(R.id.detailView);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        tvTopicTitle = findViewById(R.id.tvTopicTitle);
        tvConcepts = findViewById(R.id.tvConcepts);
        tvFormulas = findViewById(R.id.tvFormulas);
        tvExamples = findViewById(R.id.tvExamples);
        tvShortcuts = findViewById(R.id.tvShortcuts);
        btnBackToList = findViewById(R.id.btnBackToList);

        tvToolbarTitle.setText(R.string.formula_concept_vault);

        // Setup RecyclerView
        rvVaultContent.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VaultAdapter(new ArrayList<>(), this::showTopicDetail);
        rvVaultContent.setAdapter(adapter);

        setupCategorySelection();
        setupSearch();

        btnBackToList.setOnClickListener(v -> {
            detailView.setVisibility(View.GONE);
            rvVaultContent.setVisibility(View.VISIBLE);
            findViewById(R.id.categorySelectionScroll).setVisibility(View.VISIBLE);
            findViewById(R.id.searchContainer).setVisibility(View.VISIBLE);
        });

        setupBottomNavigation();
        
        // Handle back navigation using the modern API
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (detailView.getVisibility() == View.VISIBLE) {
                    btnBackToList.performClick();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Load initial data
        loadTopics(currentCategory);
    }

    private void setupCategorySelection() {
        chipGroupCategories.check(R.id.chipQuant);
        chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                group.check(R.id.chipQuant);
                return;
            }

            int id = checkedIds.get(0);
            if (id == R.id.chipQuant) {
                currentCategory = "Quantitative Aptitude";
            } else if (id == R.id.chipLogical) {
                currentCategory = "Logical Reasoning";
            } else if (id == R.id.chipVerbal) {
                currentCategory = "Verbal Ability";
            }
            loadTopics(currentCategory);
        });
    }

    private void setupSearch() {
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    loadTopics(currentCategory);
                } else {
                    searchTopics(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadTopics(String category) {
        List<VaultDatabaseHelper.VaultTopicData> topics = dbHelper.getTopicsByCategory(category);
        adapter.setTopicList(topics);
    }

    private void searchTopics(String query) {
        List<VaultDatabaseHelper.VaultTopicData> results = dbHelper.searchTopics(query);
        adapter.setTopicList(results);
    }

    private void showTopicDetail(VaultDatabaseHelper.VaultTopicData topic) {
        tvTopicTitle.setText(topic.title);
        tvConcepts.setText(topic.concepts);
        tvFormulas.setText(topic.formulas);
        tvExamples.setText(topic.examples);
        tvShortcuts.setText(topic.shortcuts);

        detailView.setVisibility(View.VISIBLE);
        rvVaultContent.setVisibility(View.GONE);
        findViewById(R.id.categorySelectionScroll).setVisibility(View.GONE);
        findViewById(R.id.searchContainer).setVisibility(View.GONE);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_ai_response);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_practice) {
                    startActivity(new Intent(this, PracticeCategoryActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_mock_test) {
                    startActivity(new Intent(this, MockTestTopicSelectionActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_ai_response) {
                    return true;
                } else if (id == R.id.nav_analytics) {
                    startActivity(new Intent(this, AnalyticsActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }
}
