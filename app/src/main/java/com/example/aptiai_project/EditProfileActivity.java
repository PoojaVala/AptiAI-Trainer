package com.example.aptiai_project;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.FirebaseDatabase;

public class EditProfileActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPhone;
    private SharedPreferences prefs;
    private ProgressBar progressBar;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        progressBar = findViewById(R.id.progressBar);

        // Load data from Firebase
        edtName.setText(currentUser.getDisplayName());
        edtEmail.setText(currentUser.getEmail());
        
        // Phone is in Database
        FirebaseDatabase.getInstance().getReference("users")
                .child(currentUser.getUid())
                .child("phone")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        edtPhone.setText(snapshot.getValue(String.class));
                    } else {
                        edtPhone.setText(prefs.getString("user_phone", ""));
                    }
                });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            saveProfile();
        });
    }

    private void saveProfile() {
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        // 1. Update Firebase Auth Profile
        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();

        currentUser.updateProfile(profileUpdates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // 2. Update Database (phone)
                        FirebaseDatabase.getInstance().getReference("users")
                                .child(currentUser.getUid())
                                .child("phone")
                                .setValue(phone)
                                .addOnCompleteListener(dbTask -> {
                                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                                    
                                    // 3. Update local SharedPreferences for backward compatibility
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putString("user_name", name);
                                    editor.putString("user_phone", phone);
                                    editor.apply();

                                    Toast.makeText(EditProfileActivity.this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                                    setResult(RESULT_OK);
                                    finish();
                                });
                    } else {
                        if (progressBar != null) progressBar.setVisibility(View.GONE);
                        Toast.makeText(EditProfileActivity.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
