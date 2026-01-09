package com.example.gujaratiturefalse.screens;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gujaratiturefalse.R;
import com.example.gujaratiturefalse.databinding.ActivitySignInBinding;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

public class SignInActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 1001;

    private FirebaseAuth firebaseAuth;
    private GoogleSignInClient googleSignInClient;
    private ActivitySignInBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();

        // Google Sign-In configuration
        // Use web client ID from strings.xml (should match google-services.json)
        String webClientId = getString(R.string.default_web_client_id).trim();
        if (webClientId.isEmpty()) {
            Log.e("SignInActivity", "Web client ID is empty! Check strings.xml");
            Toast.makeText(this, "Google Sign-In configuration error. Please check app configuration.", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Log package name and client ID for debugging
        String packageName = getPackageName();
        Log.d("SignInActivity", "Package: " + packageName);
        Log.d("SignInActivity", "Web Client ID: " + webClientId.substring(0, Math.min(30, webClientId.length())) + "...");
        
        try {
            GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(webClientId)
                    .requestEmail()
                    .build();

            googleSignInClient = GoogleSignIn.getClient(this, gso);
            Log.d("SignInActivity", "Google Sign-In client initialized successfully");
        } catch (Exception e) {
            Log.e("SignInActivity", "Failed to initialize Google Sign-In client", e);
            Toast.makeText(this, "Failed to initialize Google Sign-In. Please check configuration.", Toast.LENGTH_LONG).show();
            return;
        }

        binding.btnGoogleSignIn.setOnClickListener(v -> signIn());
    }

    /** Auto-login if user is already authenticated*/
    @Override
    protected void onStart() {
        super.onStart();
        if (firebaseAuth.getCurrentUser() != null) {
            openMain();
        }
    }

    /**
     * Start Google Sign-In
     */
    private void signIn() {
        try {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        } catch (Exception e) {
            Log.e("SignInActivity", "Error starting Google Sign-In", e);
            Toast.makeText(this, "Unable to start Google Sign-In. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);

                if (account == null || account.getIdToken() == null) {
                    Toast.makeText(this, "Google sign-in failed line one", Toast.LENGTH_SHORT).show();
                    return;
                }
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                int statusCode = e.getStatusCode();
                String errorMessage;
                
                switch (statusCode) {
                    case 10: // DEVELOPER_ERROR
                        errorMessage = "SHA-1 certificate mismatch. The APK must be signed with the keystore registered in Firebase Console. Please rebuild the release APK.";
                        Log.e("SignInActivity", "DEVELOPER_ERROR (10): SHA-1 certificate mismatch");
                        Log.e("SignInActivity", "Package: " + getPackageName());
                        Log.e("SignInActivity", "Expected SHA-1 in Firebase: ef52da9222794e7d891c58acfc6c926ac3f1647a");
                        Log.e("SignInActivity", "Make sure the release APK is built with the debug keystore");
                        break;
                    case 7: // NETWORK_ERROR
                        errorMessage = "Network error. Please check your internet connection.";
                        break;
                    case 8: // INTERNAL_ERROR
                        errorMessage = "Internal error. Please try again.";
                        break;
                    default:
                        errorMessage = "Google sign-in failed with error code: " + statusCode;
                }
                
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                Log.e("SignInActivity", "Google Sign-In Error Code: " + statusCode);
                Log.e("SignInActivity", "Error Message: " + e.getMessage());
                if (e.getCause() != null) {
                    Log.e("SignInActivity", "Cause: " + e.getCause().getMessage());
                }
            }
        }
    }

    /** Authenticate with Firebase using Google token  */
    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        openMain();
                    } else {
                        Toast.makeText(this,
                                "Firebase Authentication Failed",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e("SignInActivity",
                        "Firebase auth error", e));
    }

    private void openMain() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
