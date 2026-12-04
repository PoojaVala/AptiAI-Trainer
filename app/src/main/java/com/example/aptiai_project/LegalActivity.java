package com.example.aptiai_project;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LegalActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legal);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String type = getIntent().getStringExtra("type");
        TextView txtTitle = findViewById(R.id.txtToolbarTitle);
        TextView txtContent = findViewById(R.id.txtLegalContent);

        if ("privacy".equals(type)) {
            txtTitle.setText("Privacy Policy");
            txtContent.setText(getPrivacyPolicy());
        } else {
            txtTitle.setText("Terms of Service");
            txtContent.setText(getTermsOfService());
        }
    }

    private String getPrivacyPolicy() {
        return "Last Updated: October 2023\n\n" +
                "1. Data Collection\n" +
                "We collect personal information such as your name, email address, and resume content to provide a personalized interview experience.\n\n" +
                "2. Audio Data\n" +
                "AptiAI processes your voice input locally or via secure cloud APIs for real-time speech-to-text conversion. We do not store or share your raw audio recordings.\n\n" +
                "3. AI Evaluation\n" +
                "Your resume data and interview responses are analyzed by Gemini AI to generate questions and feedback. This data is handled according to Google's Enterprise Privacy standards.\n\n" +
                "4. Storage\n" +
                "Your performance metrics, bookmarks, and achievements are stored securely on your device and our cloud servers.\n\n" +
                "5. Third-Party Services\n" +
                "We use Google Gemini API for AI processing and Firebase for backend services. These partners have their own privacy policies.\n\n" +
                "6. Your Rights\n" +
                "You can request account deletion at any time through the settings menu.";
    }

    private String getTermsOfService() {
        return "Last Updated: October 2023\n\n" +
                "1. Acceptance of Terms\n" +
                "By using AptiAI, you agree to these Terms of Service and our Privacy Policy.\n\n" +
                "2. User Conduct\n" +
                "You agree to use the platform for professional development. Any misuse or attempts to reverse-engineer the AI logic are prohibited.\n\n" +
                "3. Intellectual Property\n" +
                "All content, including the AI logic and UI design, is the property of AptiAI. You retain ownership of your resumes and responses.\n\n" +
                "4. Disclaimer of Warranty\n" +
                "AptiAI provides interview training 'as is'. While we strive for accuracy, AI-generated feedback is for guidance only and does not guarantee job placement.\n\n" +
                "5. Limitation of Liability\n" +
                "AptiAI shall not be liable for any indirect or consequential damages arising from the use of the platform.\n\n" +
                "6. Changes to Terms\n" +
                "We reserve the right to modify these terms. Continued use of the app constitutes acceptance of updated terms.";
    }
}
