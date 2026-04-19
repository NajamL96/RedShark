package com.redshark;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.Group;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import com.shawnlin.numberpicker.NumberPicker;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class BottomBarActivity extends AppCompatActivity {

    ImageView maleImageView, femaleImageView,languageImageView;
    ImageView addPostRadioImageView, addRecordedClassRadioImageView, addLiveClassRadioImageView;
    public static String adTypeSelected = "Post";
    public static Group chooseBikeGroup,filterGroup;
    public static String differentiate = "allPost";
    public static ImageView filterApplyImageView;
    public static CardView waterbikeEnjoyImageView,waterbikeFitnessImageView;
    Group filterClassesGroup, addPostGroup;
    ImageView home, liveClasses, add, training, leaderboard,profileImageView;
    private Fragment homeFragment = new HomeFragment();
    private Fragment liveClassesFragment = new LiveClassesFragment();
    private Fragment addPostFragment = new AddFragment();
    private Fragment trainingFragment = new TrainingFragment();
    private Fragment leaderboardFragment = new LeaderboardFragment();
    private Fragment activeFragment = homeFragment;
    FragmentManager fragmentManager = getSupportFragmentManager();
    private TextView headerTextView;
    public static  int from , to;
    public static String navigation = "null";

    public static String gender = "AllPost";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bottom_bar);

        profileImageView = findViewById(R.id.profileImageView);
        waterbikeEnjoyImageView = (CardView) findViewById(R.id.waterbikeEnjoyImageView);
        waterbikeFitnessImageView = (CardView) findViewById(R.id.waterbikeFitnessImageView);
        final NumberPicker fromNumberPicker  = (NumberPicker) findViewById(R.id.fromNumberPicker);
        final NumberPicker toNumberPicker = (NumberPicker) findViewById(R.id.toNumberPicker);
        filterApplyImageView = (ImageView) findViewById(R.id.filterApplyImageView);

        fromNumberPicker.setOnScrollListener(new NumberPicker.OnScrollListener() {
            @Override
            public void onScrollStateChange(NumberPicker picker, int scrollState) {
                if (scrollState == SCROLL_STATE_IDLE) {
                    Log.e("mklj",""+ picker.getValue());
                    from = picker.getValue();

                }
            }
        });
        toNumberPicker.setOnScrollListener(new NumberPicker.OnScrollListener() {
            @Override
            public void onScrollStateChange(NumberPicker picker, int scrollState) {
                if (scrollState == SCROLL_STATE_IDLE) {
                    Log.e("mklj",""+ picker.getValue());
                    to = picker.getValue();
                }
            }
        });

//        HomeFragment fragment = (HomeFragment) getFragmentManager().findFragmentById(R.id.home_frag);
//        fragment.chooseBike();

        findViewById(R.id.profileImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(BottomBarActivity.this, ProfileActivity.class));
            }
        });
        findViewById(R.id.okImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                HomeFragment.staticHomeFragment.getPosts();
            }
        });
        filterClassesGroup = findViewById(R.id.filterClassesGroup);
        chooseBikeGroup = findViewById(R.id.chooseBikeGroup);
        filterGroup = findViewById(R.id.filterGroup);
        addPostGroup = findViewById(R.id.addPostGroup);
        headerTextView = findViewById(R.id.headerTextView);
        languageImageView = findViewById(R.id.languageImageView);
        addPostRadioImageView = findViewById(R.id.addPostRadioImageView);
        addRecordedClassRadioImageView = findViewById(R.id.addRecordedClassRadioImageView);
        addLiveClassRadioImageView = findViewById(R.id.addLiveClassRadioImageView);

        FirebaseFirestore.getInstance().collection("Users")
                .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {

                if (documentSnapshot.exists()){

                    UserModel Users = documentSnapshot.toObject(UserModel.class);
                    Log.e("yesJOBmodel",""+Users.getImageUrl());
                    if (Users.getImageUrl() != null) {
                        Glide.with(getApplicationContext()).load(Users.getImageUrl()).into(profileImageView);
                    }
                }
            }
        });

        languageImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(BottomBarActivity.this,RegistrationMenuActivity.class));
                finish();
            }
        });
        findViewById(R.id.cancelImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                chooseBikeGroup.setVisibility(View.GONE);
            }
        });
        findViewById(R.id.okImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                chooseBikeGroup.setVisibility(View.GONE);
            }
        });
        findViewById(R.id.filterImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                filterClassesGroup.setVisibility(View.VISIBLE);
            }
        });
        findViewById(R.id.doneImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                filterClassesGroup.setVisibility(View.GONE);
            }
        });
        findViewById(R.id.filterHeaderImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                findViewById(R.id.filterGroup).setVisibility(View.VISIBLE);
            }
        });
        findViewById(R.id.filterApplyImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                findViewById(R.id.filterGroup).setVisibility(View.GONE);
                Log.e("qwertyuiop",""+fromNumberPicker.getValue());

            }
        });
        maleImageView = findViewById(R.id.maleImageView);
        femaleImageView = findViewById(R.id.femaleImageView);
        maleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                gender = "male";
                maleImageView.setImageResource(R.drawable.male_sel);
                femaleImageView.setImageResource(R.drawable.female_unsel);
            }
        });
        femaleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                gender = "female";
                maleImageView.setImageResource(R.drawable.male_unsel);
                femaleImageView.setImageResource(R.drawable.female_sel);
            }
        });

        fragmentManager.beginTransaction().add(R.id.fragmentLayout, leaderboardFragment, "5")
                .hide(leaderboardFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentLayout, trainingFragment, "4")
                .hide(trainingFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentLayout, addPostFragment, "3")
                .hide(addPostFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentLayout, liveClassesFragment, "2")
                .hide(liveClassesFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentLayout, homeFragment, "1").commit();
        home = findViewById(R.id.home);
        liveClasses = findViewById(R.id.liveClasses);
        add = findViewById(R.id.add);
        training = findViewById(R.id.training);
        leaderboard = findViewById(R.id.leaderboard);
        findViewById(R.id.home).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(activeFragment != homeFragment) {
                    fragmentManager.beginTransaction().hide(activeFragment).show(homeFragment).commit();
                    headerTextView.setText(getString(R.string.home));
                    findViewById(R.id.filterImageView).setVisibility(View.GONE);
                    activeFragment = homeFragment;
                    changeBottomBar(home, R.drawable.home_sel);
                }
            }
        });
        findViewById(R.id.liveClasses).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(activeFragment != liveClassesFragment) {
                    fragmentManager.beginTransaction().hide(activeFragment).show(liveClassesFragment).commit();
                    headerTextView.setText(getString(R.string.live_classes));
                    findViewById(R.id.filterImageView).setVisibility(View.VISIBLE);
                    activeFragment = liveClassesFragment;
                    changeBottomBar(liveClasses, R.drawable.live_class_sel);
                }
            }
        });
        findViewById(R.id.add).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addPostGroup.setVisibility(View.VISIBLE);
            }
        });
        findViewById(R.id.training).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(activeFragment != trainingFragment) {
                    fragmentManager.beginTransaction().hide(activeFragment).show(trainingFragment).commit();
                    headerTextView.setText(getString(R.string.free_training));
                    activeFragment = trainingFragment;
                    changeBottomBar(training, R.drawable.training_unsel);
                }
            }
        });
        findViewById(R.id.leaderboard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(activeFragment != leaderboardFragment) {
                    fragmentManager.beginTransaction().hide(activeFragment).show(leaderboardFragment).commit();
                    headerTextView.setText(getString(R.string.leaderboard));
                    activeFragment = leaderboardFragment;
                    changeBottomBar(leaderboard, R.drawable.leaderboard_sel);
                }
            }
        });
        findViewById(R.id.addPost).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                adTypeSelected = "Post";
                addPostRadioImageView.setImageResource(R.drawable.radio_btn_sel);
                addRecordedClassRadioImageView.setImageResource(R.drawable.radio_btn_unsel);
                addLiveClassRadioImageView.setImageResource(R.drawable.radio_btn_unsel);
            }
        });
        findViewById(R.id.addRecordedClass).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                adTypeSelected = "Recorded";
                addPostRadioImageView.setImageResource(R.drawable.radio_btn_unsel);
                addRecordedClassRadioImageView.setImageResource(R.drawable.radio_btn_sel);
                addLiveClassRadioImageView.setImageResource(R.drawable.radio_btn_unsel);
            }
        });
        findViewById(R.id.addLiveClass).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                adTypeSelected = "Live";
                addPostRadioImageView.setImageResource(R.drawable.radio_btn_unsel);
                addRecordedClassRadioImageView.setImageResource(R.drawable.radio_btn_unsel);
                addLiveClassRadioImageView.setImageResource(R.drawable.radio_btn_sel);
            }
        });
        findViewById(R.id.okPostImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addPostGroup.setVisibility(View.GONE);
                fragmentManager.beginTransaction().hide(activeFragment).show(addPostFragment).commit();
                activeFragment = addPostFragment;
                if(adTypeSelected.equalsIgnoreCase("Post")) {
                    headerTextView.setText(getString(R.string.add_a_post));
                    if(AddFragment.locationCardView != null && AddFragment.distanceCardView != null) {
                        AddFragment.locationCardView.setVisibility(View.VISIBLE);
                        AddFragment.distanceCardView.setVisibility(View.VISIBLE);
                        AddFragment.differentiate = "Posts";
                    }
                }
                else if(adTypeSelected.equalsIgnoreCase("Recorded")) {
                    headerTextView.setText(getString(R.string.add_recorded_class));
                    if(AddFragment.locationCardView != null && AddFragment.distanceCardView != null) {
                        AddFragment.locationCardView.setVisibility(View.GONE);
                        AddFragment.distanceCardView.setVisibility(View.GONE);
                        AddFragment.differentiate = "RecordedClass";
                    }
                }
                else if(adTypeSelected.equalsIgnoreCase("Live")) {
                    headerTextView.setText(getString(R.string.add_live_class));
                    if(AddFragment.locationCardView != null && AddFragment.distanceCardView != null) {
                        AddFragment.locationCardView.setVisibility(View.GONE);
                        AddFragment.distanceCardView.setVisibility(View.GONE);
                        AddFragment.differentiate = "LiveClass";
                    }
                }
                changeBottomBar(add, R.drawable.plus_bottom_bar);
            }
        });

    }
    private void changeBottomBar(ImageView selectedImageView, int image) {
        home.setImageResource(R.drawable.home_unsel);
        liveClasses.setImageResource(R.drawable.live_class_unsel);
        add.setImageResource(R.drawable.plus_bottom_bar);
        training.setImageResource(R.drawable.training_unsel);
        leaderboard.setImageResource(R.drawable.leaderboard_unsel);
        selectedImageView.setImageResource(image);
    }
    private class MyListener implements NumberPicker.OnValueChangeListener {
        @Override
        public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
            //get new value and convert it to String
            //if you want to use variable value elsewhere, declare it as a field
            //of your main function
            String value = "" + newVal;
        }
    }
}