package com.example.aptiai_project;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.net.Uri;
import android.provider.OpenableColumns;
import android.database.Cursor;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

public class AiInterviewHomeActivity extends AppCompatActivity {

    private String selectedType = "HR"; // Default
    private String selectedLevel = "L1"; // Default
    private String resumeText = "";
    private String resumeFileName = "";
    private static final int PICK_PDF_FILE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_interview_home);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnStartInterview = findViewById(R.id.btnStartInterview);
        
        CardView cardHR = findViewById(R.id.cardHR);
        CardView cardTechnical = findViewById(R.id.cardTechnical);
        CardView cardMock = findViewById(R.id.cardMock);
        CardView cardBehavioral = findViewById(R.id.cardBehavioral);
        
        CardView cardGoogle = findViewById(R.id.cardGoogle);
        CardView cardAmazon = findViewById(R.id.cardAmazon);
        CardView cardTCS = findViewById(R.id.cardTCS);

        TextView tvLevelHeader = findViewById(R.id.tvLevelHeader);
        View levelScrollView = findViewById(R.id.levelScrollView);

        CardView cardLevelL1 = findViewById(R.id.cardLevelL1);
        CardView cardLevelL2 = findViewById(R.id.cardLevelL2);
        CardView cardLevelL3 = findViewById(R.id.cardLevelL3);
        CardView cardLevelL4 = findViewById(R.id.cardLevelL4);

        CardView cardUploadResume = findViewById(R.id.cardUploadResume);
        TextView tvResumeTitle = findViewById(R.id.tvResumeTitle);
        TextView tvResumeSubtitle = findViewById(R.id.tvResumeSubtitle);

        btnBack.setOnClickListener(v -> finish());

        // Setup Selection Logic
        cardHR.setOnClickListener(v -> {
            selectCard("HR", cardHR, cardTechnical, cardMock, cardBehavioral, cardGoogle, cardAmazon, cardTCS);
            tvLevelHeader.setVisibility(View.GONE);
            levelScrollView.setVisibility(View.GONE);
        });
        cardTechnical.setOnClickListener(v -> {
            selectCard("Technical", cardTechnical, cardHR, cardMock, cardBehavioral, cardGoogle, cardAmazon, cardTCS);
            tvLevelHeader.setVisibility(View.VISIBLE);
            levelScrollView.setVisibility(View.VISIBLE);
            updateLevelTexts("Junior", "Intermediate", "Senior", "Architect");
        });
        cardMock.setOnClickListener(v -> {
            selectCard("Stress", cardMock, cardHR, cardTechnical, cardBehavioral, cardGoogle, cardAmazon, cardTCS);
            tvLevelHeader.setVisibility(View.GONE);
            levelScrollView.setVisibility(View.GONE);
        });
        cardBehavioral.setOnClickListener(v -> {
            selectCard("Behavioral", cardBehavioral, cardHR, cardTechnical, cardMock, cardGoogle, cardAmazon, cardTCS);
            tvLevelHeader.setVisibility(View.GONE);
            levelScrollView.setVisibility(View.GONE);
        });

        cardGoogle.setOnClickListener(v -> {
            selectCard("Google", cardGoogle, cardHR, cardTechnical, cardMock, cardBehavioral, cardAmazon, cardTCS);
            tvLevelHeader.setVisibility(View.VISIBLE);
            levelScrollView.setVisibility(View.VISIBLE);
            updateLevelTexts("L3", "L4", "L5", "L6");
        });
        cardAmazon.setOnClickListener(v -> {
            selectCard("Amazon", cardAmazon, cardHR, cardTechnical, cardMock, cardBehavioral, cardGoogle, cardTCS);
            tvLevelHeader.setVisibility(View.VISIBLE);
            levelScrollView.setVisibility(View.VISIBLE);
            updateLevelTexts("L4", "L5", "L6", "L7");
        });
        cardTCS.setOnClickListener(v -> {
            selectCard("TCS", cardTCS, cardHR, cardTechnical, cardMock, cardBehavioral, cardGoogle, cardAmazon);
            tvLevelHeader.setVisibility(View.VISIBLE);
            levelScrollView.setVisibility(View.VISIBLE);
            updateLevelTexts("Ninja", "Digital", "Prime", "Innovator");
        });

        // Level Selection Logic
        cardLevelL1.setOnClickListener(v -> selectLevel("L1", cardLevelL1, cardLevelL2, cardLevelL3, cardLevelL4));
        cardLevelL2.setOnClickListener(v -> selectLevel("L2", cardLevelL2, cardLevelL1, cardLevelL3, cardLevelL4));
        cardLevelL3.setOnClickListener(v -> selectLevel("L3", cardLevelL3, cardLevelL1, cardLevelL2, cardLevelL4));
        cardLevelL4.setOnClickListener(v -> selectLevel("L4", cardLevelL4, cardLevelL1, cardLevelL2, cardLevelL3));

        cardUploadResume.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, "Select Resume PDF"), PICK_PDF_FILE);
        });

        // Initial Selection
        selectCard("HR", cardHR, cardTechnical, cardMock, cardBehavioral, cardGoogle, cardAmazon, cardTCS);
        selectLevel("L1", cardLevelL1, cardLevelL2, cardLevelL3, cardLevelL4);

        btnStartInterview.setOnClickListener(v -> {
            ProgressDialog progress = new ProgressDialog(this);
            String levelDisplay = getLevelDisplayName();
            progress.setMessage("Preparing " + levelDisplay + " " + selectedType + " Interview...");
            progress.setCancelable(false);
            progress.show();

            new Handler().postDelayed(() -> {
                progress.dismiss();
                Intent intent = new Intent(this, AiSessionActivity.class);
                intent.putExtra("interview_type", selectedType);
                intent.putExtra("interview_level", selectedLevel);
                intent.putExtra("interview_level_display", levelDisplay);
                if (!resumeText.isEmpty()) {
                    intent.putExtra("resume_text", resumeText);
                }
                startActivity(intent);
            }, 1500);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PDF_FILE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            resumeFileName = getFileName(uri);
            extractTextFromPdf(uri);
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) result = cursor.getString(index);
                }
            } finally {
                cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result;
    }

    private void extractTextFromPdf(Uri uri) {
        new Thread(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                PdfReader reader = new PdfReader(inputStream);
                PdfDocument pdfDoc = new PdfDocument(reader);
                StringBuilder text = new StringBuilder();
                for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
                    text.append(PdfTextExtractor.getTextFromPage(pdfDoc.getPage(i)));
                }
                pdfDoc.close();
                String extractedText = text.toString();

                runOnUiThread(() -> {
                    resumeText = extractedText;
                    Toast.makeText(this, "Resume '" + resumeFileName + "' linked and parsed!", Toast.LENGTH_SHORT).show();
                    TextView tvResumeTitle = findViewById(R.id.tvResumeTitle);
                    tvResumeTitle.setText("Resume Linked");
                    TextView tvResumeSubtitle = findViewById(R.id.tvResumeSubtitle);
                    tvResumeSubtitle.setText(resumeFileName);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Failed to parse PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updateLevelTexts(String l1, String l2, String l3, String l4) {
        ((TextView) findViewById(R.id.tvL1)).setText(l1);
        ((TextView) findViewById(R.id.tvL2)).setText(l2);
        ((TextView) findViewById(R.id.tvL3)).setText(l3);
        ((TextView) findViewById(R.id.tvL4)).setText(l4);
    }

    private String getLevelDisplayName() {
        switch (selectedLevel) {
            case "L1": return ((TextView) findViewById(R.id.tvL1)).getText().toString();
            case "L2": return ((TextView) findViewById(R.id.tvL2)).getText().toString();
            case "L3": return ((TextView) findViewById(R.id.tvL3)).getText().toString();
            case "L4": return ((TextView) findViewById(R.id.tvL4)).getText().toString();
            default: return "Entry";
        }
    }

    private void selectCard(String type, CardView selected, CardView... others) {
        selectedType = type;
        selected.setCardBackgroundColor(getResources().getColor(R.color.blue_600));
        // Reset others
        for (CardView other : others) {
            other.setCardBackgroundColor(getResources().getColor(R.color.white));
        }
    }

    private void selectLevel(String level, CardView selected, CardView... others) {
        selectedLevel = level;
        selected.setCardBackgroundColor(getResources().getColor(R.color.blue_600));
        // Reset others
        for (CardView other : others) {
            other.setCardBackgroundColor(getResources().getColor(R.color.white));
        }
    }
}
