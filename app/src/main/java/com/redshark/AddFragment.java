package com.redshark;

import static android.app.Activity.RESULT_OK;

import static com.facebook.FacebookSdk.getApplicationContext;
import static com.redshark.AddLocation.latitude;
import static com.redshark.AddLocation.longitude;


import static java.lang.System.currentTimeMillis;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddFragment extends Fragment {

    ImageView btnUpload,uploadBG,date;
    FirebaseStorage storage;
    StorageReference storageReference;
    Uri imageUri;
    int mHour;
    int mMinute;
    long RemainTimeStamp;
    String timeStamp;
    public static TextView adressLocation;
    boolean enjoy ;
    boolean fitness ;
    String gender, age;
    final Calendar myCalendar = Calendar.getInstance();
    ConstraintLayout timepick,locationAdd,BikeEnjoy,BikeFitness;
    EditText title,distanceEdittext,datepicker,timePicker;
    TextView WaterBikeEditText,WaterBikeRecordEditText;
    public static String differentiate = "Posts";


    public static CardView locationCardView, distanceCardView;
    public AddFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add, container, false);


    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        locationCardView = view.findViewById(R.id.locationCardView);
        distanceCardView = view.findViewById(R.id.distanceCardView);
        uploadBG = view.findViewById(R.id.uploadBG);
        btnUpload = view.findViewById(R.id.btnUpload);
        title = view.findViewById(R.id.title);
        WaterBikeEditText = view.findViewById(R.id.WaterBikeEditText);
        WaterBikeRecordEditText = view.findViewById(R.id.WaterBikeRecordEditText);
        BikeEnjoy = view.findViewById(R.id.BikeEnjoy);
        BikeFitness = view.findViewById(R.id.BikeFitness);
        date =view.findViewById(R.id.date);
        distanceEdittext = view.findViewById(R.id.distanceEdittext);
        datepicker = view.findViewById(R.id.datepicker);
        timePicker = view.findViewById(R.id.timePicker);
        locationAdd = view.findViewById(R.id.locationAdd);
        storage = FirebaseStorage.getInstance();
        timepick = view.findViewById(R.id.timepick);
        storageReference = storage.getReference();
        uploadBG = view.findViewById(R.id.uploadBG);
        adressLocation = view.findViewById(R.id.adressLocation);

        timeStamp = String.valueOf(currentTimeMillis()/1000);



        DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {

                
                // TODO Auto-generated method stub
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }

        };


        datepicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                new DatePickerDialog(getActivity(),R.style.datepicker, date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        timepick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                timePicker();
            }
        });

        uploadBG.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                choosePicture();
            }
        });
        BikeEnjoy.setOnClickListener(new View.OnClickListener() {

            @SuppressLint("ResourceAsColor")
            public void onClick(View view) {
                enjoy = true;
                fitness = false;
                BikeEnjoy.setBackgroundResource(R.drawable.orange_rounded_bg);
                BikeFitness.setBackgroundResource(R.drawable.choose_bike_bg);
                WaterBikeEditText.setTextColor(R.color.white);
                WaterBikeRecordEditText.setTextColor(R.color.black);
            }
        });
        BikeFitness.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("ResourceAsColor")
            @Override
            public void onClick(View view) {
                enjoy = false;
                fitness = true;
                BikeEnjoy.setBackgroundResource(R.drawable.choose_bike_bg);
                BikeFitness.setBackgroundResource(R.drawable.orange_rounded_bg);
                WaterBikeEditText.setTextColor(R.color.black);
                WaterBikeRecordEditText.setTextColor(R.color.white);
            }
        });


        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                uploadUserImage();
            }
        });



        locationAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                startActivity(new Intent(getContext(),PremissionsActivity.class));
                PremissionsActivity.activity = "AddFragment";

            }
        });
        getUser();


    }
    private void updateLabel() {
        String myFormat = "dd MMM yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        datepicker.setText(sdf.format(myCalendar.getTime()));
    }

    private void choosePicture(){

        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent,1);

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK ) {

            imageUri = data.getData();

        }
    }




    public void uploadUserImage() {
        Log.e("cleed","called");

        if(imageUri != null) {
            final ProgressDialog pd = new ProgressDialog(getContext());
            pd.setTitle("Uploading");
            pd.show();

            final StorageReference uploader = storageReference.child("image/" + "img" + System.currentTimeMillis());
            uploader.putFile(imageUri)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                            uploader.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {

                                    final Map<String, Object> map = new HashMap<>();
                                    map.put("imageUrl", uri.toString());
                                    map.put("UserID",String.valueOf(FirebaseAuth.getInstance().getUid()));
                                    map.put("title",title.getText().toString().trim());
                                    map.put("distance",distanceEdittext.getText().toString().trim());
                                    map.put("date",datepicker.getText().toString().trim());
                                    map.put("time",timePicker.getText().toString().trim());
                                    map.put("RemaintimeStamp", RemainTimeStamp);
                                    map.put("Location",adressLocation.getText().toString().trim());
                                    map.put("waterBikeEnjoy",enjoy);
                                    map.put("waterBikeFitness",fitness);
                                    map.put("latitude",latitude);
                                    map.put("longitude",longitude);

                                    if (gender != null) {
                                        map.put("gender", gender);
                                        map.put("age", age);
                                    }

                                    FirebaseFirestore.getInstance().collection(differentiate)
                                            .document(timeStamp)
                                            .set(map, SetOptions.merge())
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {
                                                    Toast.makeText(getApplicationContext(), "Updated Successfully", Toast.LENGTH_SHORT).show();
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {

                                                }
                                            });
                                    pd.dismiss();

                                }
                            });


                        }
                    }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot) {
                    float percent = (100 * snapshot.getBytesTransferred()) / snapshot.getTotalByteCount();
                    pd.setMessage("Uploaded :" + (int) percent + "%");
                }
            });
        }
    }
    private void getUser(){
        FirebaseFirestore.getInstance().collection("Users")
                .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                    @Override
                    public void onEvent(@Nullable DocumentSnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null){
                            Log.e("JobsError",error.getMessage());
                        }
                        if (value != null){
                            UserModel Users = value.toObject(UserModel.class);
                            Log.e("currentuser",""+Users.getImageUrl());

                            gender = Users.getGender();
                            age = Users.getAge();


                        }
                    }
                });
    }
    private void timePicker() {
        // Get Current Time
        mHour = myCalendar.get(Calendar.HOUR_OF_DAY);
        mMinute = myCalendar.get(Calendar.MINUTE);


        // Launch Time Picker Dialog
        TimePickerDialog timePickerDialog = new TimePickerDialog(getContext(), R.style.DatePickerLight,
                new TimePickerDialog.OnTimeSetListener() {

                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        myCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        myCalendar.set(Calendar.MINUTE, minute);
                        myCalendar.set(Calendar.DATE, myCalendar.get(Calendar.DAY_OF_MONTH));
                        RemainTimeStamp = myCalendar.getTimeInMillis();

                        Log.e("TimeDate",""+ RemainTimeStamp);
                        timePicker.setText(getTime(myCalendar.getTimeInMillis()));

                    }
                }, mHour, mMinute, false);
        timePickerDialog.show();
        timePickerDialog.getButton(TimePickerDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.colorPrimary));
        timePickerDialog.getButton(TimePickerDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.colorPrimary));

    }


    private String getTime(long time) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(time);
        String date = DateFormat.format("hh:mm a", cal).toString();
        return date;
    }
}