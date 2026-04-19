package com.redshark;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText passwordEditText,loginEmail;
    ImageView passwordShowHideImageView,googleSignIn,loginImageView;
    ProgressDialog progress;

    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private final static int RC_SIGN_IN = 123;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginImageView = findViewById(R.id.loginImageView);
        loginEmail = findViewById(R.id.loginEmail);
        googleSignIn = findViewById(R.id.googleSignIn);
        passwordEditText = findViewById(R.id.passwordEditText);
        passwordShowHideImageView = findViewById(R.id.passwordShowHideImageView);

        createRequest();

        mAuth = FirebaseAuth.getInstance();

        googleSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                signIn();
            }
        });

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            startActivity(new Intent(getApplicationContext(), BottomBarActivity.class));
            finish();
        }

        findViewById(R.id.passwordShowHideImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(passwordEditText.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())){
                    passwordEditText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    passwordShowHideImageView.setImageResource(R.drawable.hide);

                }
                else {
                    passwordShowHideImageView.setImageResource(R.drawable.show);
                    passwordEditText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                }
                passwordEditText.setSelection(passwordEditText.length());
            }
        });
        findViewById(R.id.loginImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (loginEmail.getText().toString().isEmpty()){
                    Toast.makeText(LoginActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                }else if (passwordEditText.getText().toString().isEmpty()){
                    Toast.makeText(LoginActivity.this, "Please enter your password", Toast.LENGTH_SHORT).show();
                }else {
                    progress = new ProgressDialog(LoginActivity.this, R.style.AppCompatAlertDialogStyle);
                    progress.setMessage("Loading! please wait...");
                    progress.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                    progress.setCanceledOnTouchOutside(false);
                    progress.setIndeterminate(true);
                    progress.setCancelable(false);
                    progress.show();

                    FirebaseAuth.getInstance().signInWithEmailAndPassword(loginEmail.getText().toString().trim(),passwordEditText.getText().toString().trim())
                            .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                                @Override
                                public void onSuccess(AuthResult authResult) {
                                    progress.dismiss();

                                     startActivity(new Intent(LoginActivity.this, BottomBarActivity.class));
                                     finish();




                                }
                            }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            progress.dismiss();
                            Toast.makeText(LoginActivity.this, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

                }
            }
        });
        findViewById(R.id.signUpImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
                finish();
            }
        });
        findViewById(R.id.forgotPassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
            }
        });
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(LoginActivity.this, RegistrationMenuActivity.class));
        finish();
    }
    private void createRequest(){
        // Configure Google Sign In
        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void signIn() {
        progress = new ProgressDialog(LoginActivity.this, R.style.AppCompatAlertDialogStyle);
        progress.setMessage("Loading! please wait...");
        progress.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progress.setCanceledOnTouchOutside(false);
        progress.setIndeterminate(true);
        progress.setCancelable(false);
        progress.show();

        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                Log.e("signin0015","why");
                // Google Sign In was successful, authenticate with Firebase
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Log.d("GOOGLE_SIGNIN", "firebaseAuthWithGoogle:" + account.getId());
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                // Google Sign In failed, update UI appropriately
                Log.d("GOOGLE_SIGNIN", "firebaseAuthWithGoogleException:" + e.getMessage());
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnSuccessListener(new OnSuccessListener<AuthResult>() {
            @Override
            public void onSuccess(AuthResult authResult) {

                progress.dismiss();

                FirebaseUser user = mAuth.getCurrentUser();
                final Map<String, Object> map = new HashMap<>();
                map.put("name", user.getDisplayName());
                map.put("email", user.getEmail());
                map.put("phoneNumber", user.getPhoneNumber());

                if (authResult.getUser() != null){
                    Log.e("USers","working");
                    FirebaseFirestore.getInstance().collection("Users")
                            .document(authResult.getUser().getUid())
                            .set(map, SetOptions.merge())
                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void aVoid) {
                                    progress.dismiss();
                                    startActivity(
                                            new Intent(LoginActivity.this, BottomBarActivity.class)
                                    );
                                    finish();
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            progress.dismiss();
                            Log.e("UserError: ",e.getMessage());
                        }
                    });

                }
            }
        });
    }
}