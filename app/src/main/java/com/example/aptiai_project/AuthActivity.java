package com.example.aptiai_project;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;

public class AuthActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;
    private boolean isLogin = true;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private ProgressBar progressBar;

    private ImageView imgShowConfirmPassword;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    private TextView txtSignupHint;
    private TextView txtTitle;
    private TextView txtSubtitle;
    private EditText edtName;
    private EditText edtEmail;
    private EditText edtPassword;
    private EditText edtConfirmPassword;
    private TextView btnSubmit;
    private ImageView imgShowPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        mAuth = FirebaseAuth.getInstance();

        // If user is already logged in, redirect to Home
        if (mAuth.getCurrentUser() != null) {
            goToHome(mAuth.getCurrentUser().getDisplayName());
        }

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        progressBar = findViewById(R.id.progressBar);
        txtSignupHint = findViewById(R.id.txtSignupHint);
        txtTitle = findViewById(R.id.txtTitle);
        txtSubtitle = findViewById(R.id.txtSubtitle);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnSubmit = findViewById(R.id.btnSubmit);
        imgShowPassword = findViewById(R.id.imgShowPassword);
        imgShowConfirmPassword = findViewById(R.id.imgShowConfirmPassword);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnGoogle).setOnClickListener(v -> signInWithGoogle());

        imgShowPassword.setOnClickListener(v -> togglePasswordVisibility(edtPassword, imgShowPassword, true));
        imgShowConfirmPassword.setOnClickListener(v -> togglePasswordVisibility(edtConfirmPassword, imgShowConfirmPassword, false));

        findViewById(R.id.tabLogin).setOnClickListener(v -> setMode(true));
        findViewById(R.id.tabSignup).setOnClickListener(v -> setMode(false));
        txtSignupHint.setOnClickListener(v -> setMode(!isLogin));

        btnSubmit.setOnClickListener(v -> submit());

        setMode(true);
    }

    private void signInWithGoogle() {
        // Sign out from Google before starting the intent to ensure account picker shows up
        mGoogleSignInClient.signOut().addOnCompleteListener(task -> {
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });
    }

    private void setLoading(boolean loading) {
        if (progressBar != null) progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (btnSubmit != null) {
            btnSubmit.setEnabled(!loading);
            btnSubmit.setAlpha(loading ? 0.6f : 1.0f);
        }
        View googleBtn = findViewById(R.id.btnGoogle);
        if (googleBtn != null) {
            googleBtn.setEnabled(!loading);
            googleBtn.setAlpha(loading ? 0.6f : 1.0f);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                // Common error codes: 10 (Developer error/SHA-1 mismatch), 12500
                Toast.makeText(this, "Google sign in failed: " + e.getStatusCode(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        if (idToken == null) {
            Toast.makeText(this, "Google ID Token is missing.", Toast.LENGTH_SHORT).show();
            return;
        }
        setLoading(true);
        
        // Ensure any previous session is cleared before starting a new one
        mAuth.signOut();
        
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        String name = user != null ? user.getDisplayName() : "";
                        Toast.makeText(this, "Signed in as " + (user != null ? user.getEmail() : "Google User"), Toast.LENGTH_SHORT).show();
                        goToHome(name);
                    } else {
                        Exception e = task.getException();
                        String message = "Authentication Failed";
                        if (e instanceof FirebaseAuthInvalidCredentialsException) {
                            message = "The Google account credentials are invalid or expired.";
                        } else if (e instanceof FirebaseNetworkException) {
                            message = "Network error. Please check your connection.";
                        } else if (e != null) {
                            message = e.getMessage();
                        }
                        Toast.makeText(AuthActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setMode(boolean login) {
        isLogin = login;
        if (isLogin) {
            txtTitle.setText(R.string.welcome_back);
            txtSubtitle.setText(R.string.login_subtitle);
            findViewById(R.id.inputName).setVisibility(View.GONE);
            findViewById(R.id.inputConfirmPassword).setVisibility(View.GONE);
            btnSubmit.setText(R.string.login);
            setClickableText("Don't have an account? Sign Up", "Sign Up");
        } else {
            txtTitle.setText(R.string.create_account);
            txtSubtitle.setText(R.string.signup_subtitle);
            findViewById(R.id.inputName).setVisibility(View.VISIBLE);
            findViewById(R.id.inputConfirmPassword).setVisibility(View.VISIBLE);
            btnSubmit.setText(R.string.signup);
            setClickableText("Already have an account? Login", "Login");
        }
    }

    private void setClickableText(String fullText, String linkPart) {
        SpannableString spannable = new SpannableString(fullText);
        int startIndex = fullText.indexOf(linkPart);
        if (startIndex != -1) {
            int endIndex = startIndex + linkPart.length();
            spannable.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.blue_600)), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannable.setSpan(new UnderlineSpan(), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        txtSignupHint.setText(spannable);
    }

    private void submit() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();
        String confirmPass = edtConfirmPassword.getText().toString().trim();
        String name = edtName.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isLogin) {
            setLoading(true);
            // Ensure any previous session is cleared
            mAuth.signOut();
            
            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(this, task -> {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(this, "Welcome " + (user != null ? user.getEmail() : ""), Toast.LENGTH_SHORT).show();
                            goToHome(user != null ? user.getDisplayName() : "");
                        } else {
                            Exception e = task.getException();
                            String errorMessage = "Login Failed";
                            
                            if (e instanceof FirebaseAuthException) {
                                String errorCode = ((FirebaseAuthException) e).getErrorCode();
                                switch (errorCode) {
                                    case "ERROR_INVALID_CREDENTIAL":
                                    case "ERROR_WRONG_PASSWORD":
                                    case "ERROR_USER_NOT_FOUND":
                                        errorMessage = "Invalid email or password. If you are a new user, please click 'Sign Up' first.";
                                        break;
                                    case "ERROR_USER_DISABLED":
                                        errorMessage = "This account has been disabled. Please contact support.";
                                        break;
                                    case "ERROR_OPERATION_NOT_ALLOWED":
                                        errorMessage = "Email/Password sign-in is disabled. Please enable it in Firebase Console.";
                                        break;
                                    case "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL":
                                        errorMessage = "An account already exists with this email but using a different sign-in method (e.g. Google).";
                                        break;
                                    default:
                                        errorMessage = e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Login Failed (" + errorCode + ")";
                                        break;
                                }
                            } else if (e instanceof FirebaseNetworkException) {
                                errorMessage = "Network error. Please check your connection.";
                            } else if (e != null) {
                                errorMessage = e.getLocalizedMessage();
                            }
                            Toast.makeText(AuthActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 6) {
                Toast.makeText(this, "Password should be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            setLoading(true);
            // Ensure any previous session is cleared
            mAuth.signOut();
            
            mAuth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                        .setDisplayName(name).build();
                                user.updateProfile(profileUpdates).addOnCompleteListener(t -> {
                                    setLoading(false);
                                    Toast.makeText(this, "Account created: " + user.getEmail(), Toast.LENGTH_SHORT).show();
                                    goToHome(name);
                                });
                            } else {
                                setLoading(false);
                                goToHome(name);
                            }
                        } else {
                            setLoading(false);
                            Exception e = task.getException();
                            String errorMessage = "Signup Failed";
                            if (e instanceof FirebaseAuthUserCollisionException) {
                                errorMessage = "This email is already registered. Please login.";
                            } else if (e instanceof FirebaseNetworkException) {
                                errorMessage = "Network error. Please check your connection.";
                            } else if (e != null) {
                                errorMessage = e.getLocalizedMessage();
                            }
                            Toast.makeText(AuthActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }

    private void goToHome(String name) {
        Intent i = new Intent(this, HomeActivity.class);
        i.putExtra("user_name", name);
        startActivity(i);
        finish();
    }

    private void togglePasswordVisibility(EditText editText, ImageView imageView, boolean isMainPassword) {
        boolean isVisible = isMainPassword ? isPasswordVisible : isConfirmPasswordVisible;
        if (isVisible) {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            imageView.setImageResource(R.drawable.ic_eye_closed);
        } else {
            editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            imageView.setImageResource(R.drawable.ic_eye_open);
        }
        if (isMainPassword) isPasswordVisible = !isPasswordVisible;
        else isConfirmPasswordVisible = !isConfirmPasswordVisible;
        editText.setSelection(editText.getText().length());
    }
}
