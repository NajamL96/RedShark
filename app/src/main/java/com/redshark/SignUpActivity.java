package com.redshark;

import static com.redshark.R.drawable.borrom_bar_bg;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    EditText passwordEditText, confirmPasswordEditText,signUpName,signUpPhoneNumber,signUpEmail,DOBEditText;
    ImageView passwordShowHideImageView, confirmPasswordShowHideImageView,signUpGoogle,btnFacebook;
    ProgressDialog progress;
    String age;
    LinearLayout maleLinear,femaleLinear;
    TextView maleTextview,femaleTextview;
    DatePickerDialog.OnDateSetListener date;
    final Calendar myCalendar = Calendar.getInstance();
    private GoogleSignInClient mGoogleSignInClient;
    private final static int RC_SIGN_IN = 123;
    String gender;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        DOBEditText = findViewById(R.id.DOBEditText);

        maleLinear = findViewById(R.id.maleLinear);
        femaleLinear = findViewById(R.id.femaleLinear);

        btnFacebook = findViewById(R.id.btnFacebook);

        signUpGoogle = findViewById(R.id.signUpGoogle);
        signUpName = findViewById(R.id.signUpName);
        signUpEmail = findViewById(R.id.signUpEmail);
        signUpPhoneNumber = findViewById(R.id.signUpPhoneNumber);
        passwordEditText = findViewById(R.id.passwordEditText);
        passwordShowHideImageView = findViewById(R.id.passwordShowHideImageView);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        confirmPasswordShowHideImageView = findViewById(R.id.confirmPasswordShowHideImageView);
        DOBEditText = findViewById(R.id.DOBEditText);
        maleTextview = findViewById(R.id.maleTextview);
        femaleTextview = findViewById(R.id.femaleTextview);

        maleTextview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                gender = "male";
                maleLinear.setBackgroundResource(borrom_bar_bg);
                femaleLinear.setBackgroundResource(R.drawable.registration_text_field_bg);
            }
        });

        femaleTextview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                gender = "female";
                maleLinear.setBackgroundResource(R.drawable.registration_text_field_bg);
                femaleLinear.setBackgroundResource(borrom_bar_bg);
            }
        });

        date = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                age = getAge(year,monthOfYear,dayOfMonth);

                Log.e("yearisthis",""+ getAge(year,monthOfYear,dayOfMonth));

                updateLabel();
            }

        };

        DOBEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new DatePickerDialog(SignUpActivity.this,R.style.datepicker, date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();

            }
        });

        btnFacebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SignUpActivity.this,Facebook.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);

            }
        });

        mAuth = FirebaseAuth.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            startActivity(new Intent(getApplicationContext(), BottomBarActivity.class));
            finish();
        }



        createRequest();
        signUpGoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                signIn();
            }
        });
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
        findViewById(R.id.confirmPasswordShowHideImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(confirmPasswordEditText.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())){
                    confirmPasswordEditText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    confirmPasswordShowHideImageView.setImageResource(R.drawable.hide);

                }
                else {
                    confirmPasswordEditText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    confirmPasswordShowHideImageView.setImageResource(R.drawable.show);
                }
                confirmPasswordEditText.setSelection(confirmPasswordEditText.length());
            }
        });
        findViewById(R.id.signUpImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (signUpEmail.getText().toString().isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                }else if (signUpName.getText().toString().isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Please enter your name", Toast.LENGTH_SHORT).show();
                }else if (signUpPhoneNumber.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please enter a valid Phone Number", Toast.LENGTH_SHORT).show();
                }else if (passwordEditText.getText().toString().isEmpty()){
                    Toast.makeText(SignUpActivity.this, "Please enter your password", Toast.LENGTH_SHORT).show();
                }else if (confirmPasswordEditText.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please enter a Confirm Password", Toast.LENGTH_SHORT).show();
                }else if (!passwordEditText.getText().toString().equals(confirmPasswordEditText.getText().toString())) {
                    Toast.makeText(getApplicationContext(), "Please enter a Confirm Password", Toast.LENGTH_SHORT).show();
                }else if (DOBEditText.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please enter Date of Birth", Toast.LENGTH_SHORT).show();
                }else {
                    progress = new ProgressDialog(SignUpActivity.this, R.style.AppCompatAlertDialogStyle);
                    progress.setMessage("Loading! please wait...");
                    progress.setProgressStyle(ProgressDialog.STYLE_SPINNER);
                    progress.setCanceledOnTouchOutside(false);
                    progress.setIndeterminate(true);
                    progress.setCancelable(false);
                    progress.show();

                    FirebaseAuth.getInstance().createUserWithEmailAndPassword(signUpEmail.getText().toString().trim(),passwordEditText.getText().toString().trim())
                            .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                                @Override
                                public void onSuccess(AuthResult authResult) {
                                    progress.dismiss();
                                    final Map<String, Object> map = new HashMap<>();
                                    map.put("name", signUpName.getText().toString().trim());
                                    map.put("email", signUpEmail.getText().toString().trim());
                                    map.put("phoneNumber", signUpPhoneNumber.getText().toString().trim());
                                    map.put("dateOfBirth",DOBEditText.getText().toString());
                                    map.put("gender",gender);
                                    map.put("age",age);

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
                                                                new Intent(SignUpActivity.this, BottomBarActivity.class)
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
                            }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            progress.dismiss();
                            Toast.makeText(SignUpActivity.this, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

                }
            }
        });
        findViewById(R.id.loginImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                finish();
            }
        });
    }
    @Override
    public void onBackPressed() {
        startActivity(new Intent(SignUpActivity.this, RegistrationMenuActivity.class));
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
        progress = new ProgressDialog(SignUpActivity.this, R.style.AppCompatAlertDialogStyle);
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
                                            new Intent(SignUpActivity.this, BottomBarActivity.class)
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
    private void updateLabel() {
        String myFormat = "dd MMM yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);



        DOBEditText.setText(sdf.format(myCalendar.getTime()));
        Log.e("whatisyearrrrrr",""+ myCalendar.getTime());

    }
    private String getAge(int year, int month, int day){
        Calendar dob = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        dob.set(year, month, day);

        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);

        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)){
            age--;
        }

        Integer ageInt = new Integer(age);
        String ageS = ageInt.toString();

        return ageS;
    }
}