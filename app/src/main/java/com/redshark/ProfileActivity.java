package com.redshark;

import static com.redshark.BottomBarActivity.differentiate;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import net.idik.lib.slimadapter.SlimAdapter;
import net.idik.lib.slimadapter.SlimInjector;
import net.idik.lib.slimadapter.viewinjector.IViewInjector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    String selected = "Classes";
    ImageView classes, competitions,profileImageView;
    List<HomeModel> Posts = new ArrayList<>();
    List<HomeModel> JoinedPosts = new ArrayList<>();
    RecyclerView recyclerView, myCompetitionsRecyclerView, joinedCompetitionsRecyclerView;
    SlimAdapter slimAdapter, myCompetitionsSlimAdapter, joinedCompetitionsSlimAdapter;
    TextView deleteHeaderText,nameTextView;
    String user_ID = FirebaseAuth.getInstance().getCurrentUser().getUid();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        profileImageView = findViewById(R.id.profileImageView);
        nameTextView = findViewById(R.id.nameTextView);

        getUser();

        findViewById(R.id.backImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        findViewById(R.id.editProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class));
            }
        });
        deleteHeaderText = findViewById(R.id.deleteHeaderText);
        findViewById(R.id.yesImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                findViewById(R.id.deleteGroup).setVisibility(View.GONE);
            }
        });
        findViewById(R.id.noImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                findViewById(R.id.deleteGroup).setVisibility(View.GONE);
            }
        });
        classes  = findViewById(R.id.classes);
        competitions = findViewById(R.id.competitions);


        recyclerView = findViewById(R.id.recyclerView);
        slimAdapter = SlimAdapter.create()
                .register(R.layout.item_my_classes, new SlimInjector<HomeModel>() {
                    @Override
                    public void onInject(HomeModel data, IViewInjector injector) {

                        injector.text(R.id.detailTextView,data.getTitle());
                        injector.text(R.id.nameTimeTextView, data.getTime());
                        injector.text(R.id.dateTextView,data.getDate());
                        ImageView postImageView = (ImageView) injector.findViewById(R.id.myClassesImageview);
                        Glide.with(getApplicationContext()).load(data.getImageUrl()).into(postImageView);

                        injector.clicked(R.id.itemLayout, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(ProfileActivity.this, ClassDetailActivity.class));
                            }
                        });

                        injector.clicked(R.id.deleteImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                deleteHeaderText.setText(getString(R.string.are_you_sure_you_want_to_delete_this_class));
                                findViewById(R.id.deleteGroup).setVisibility(View.VISIBLE);
                            }
                        });
                    }
                })
                .attachTo(recyclerView);

        myCompetitionsRecyclerView = findViewById(R.id.myCompetitionsRecyclerView);
        myCompetitionsSlimAdapter = SlimAdapter.create()
                .register(R.layout.item_my_competitions, new SlimInjector<HomeModel>() {
                    @Override
                    public void onInject(HomeModel data, IViewInjector injector) {
                        injector.text(R.id.detailTextView,data.getTitle());
                      //  injector.text(R.id.nameTimeTextView, data.getTime());
                        injector.text(R.id.dateTextView,data.getDate());
                        ImageView postImageView = (ImageView) injector.findViewById(R.id.competitionImageView);
                        Glide.with(getApplicationContext()).load(data.getImageUrl()).into(postImageView);

                        injector.clicked(R.id.itemLayout, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(ProfileActivity.this, ClassDetailActivity.class));
                            }
                        });
                        injector.clicked(R.id.deleteImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                deleteHeaderText.setText(getString(R.string.are_you_sure_you_want_to_delete_this_class));
                                findViewById(R.id.deleteGroup).setVisibility(View.VISIBLE);
                            }
                        });
                    }
                })
                .attachTo(myCompetitionsRecyclerView);

        classes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!selected.equalsIgnoreCase("Classes")) {
                    selected = "Classes";
                    classes.setImageResource(R.drawable.classes_sel);
                    competitions.setImageResource(R.drawable.competitions_unsel);
                    findViewById(R.id.classesGroup).setVisibility(View.VISIBLE);
                    findViewById(R.id.competitionsScrollView).setVisibility(View.GONE);
                   // slimAdapter.updateData(Posts);
                }
            }
        });
        competitions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!selected.equalsIgnoreCase("Competitions")) {
                    selected = "Competitions";
                    classes.setImageResource(R.drawable.classes_unsel);
                    competitions.setImageResource(R.drawable.competitions_sel);
                    findViewById(R.id.classesGroup).setVisibility(View.GONE);
                    findViewById(R.id.competitionsScrollView).setVisibility(View.VISIBLE);

                }
            }
        });

        joinedCompetitionsRecyclerView = findViewById(R.id.joinedCompetitionsRecyclerView);
        joinedCompetitionsSlimAdapter = SlimAdapter.create()
                .register(R.layout.item_joined_competitions, new SlimInjector<HomeModel>() {
                    @Override
                    public void onInject(HomeModel data, IViewInjector injector) {

                        injector.text(R.id.detailTextView,data.getTitle());
                        injector.text(R.id.dateTextView, data.getDate());
                        injector.text(R.id.timeTextView,data.getTime());
                        injector.text(R.id.distanceTextView, data.getDistance());
                        ImageView postImageView = (ImageView) injector.findViewById(R.id.joincompetitionImageView);
                        Glide.with(getApplicationContext()).load(data.getImageUrl()).into(postImageView);


                        injector.clicked(R.id.itemLayout, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(ProfileActivity.this, ClassDetailActivity.class));
                            }
                        });
                        injector.clicked(R.id.startImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                PremissionsActivity.activity = "MapActivity";
                                Intent intent = new Intent(ProfileActivity.this, MapActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                intent.putExtra("detail", (Serializable) data);
                                //Intent intent1 = new Intent(ProfileActivity.this,PremissionsActivity.class);
                                startActivity(intent);

                            }
                        });
                    }
                })
                .attachTo(joinedCompetitionsRecyclerView);

        getPosts();
        getJoinedPosts();

    }
    public void getPosts(){
        FirebaseFirestore.getInstance().collection("Posts")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null){
                            Log.e("JobsError",error.getMessage());
                        }

                        if (value != null){
                            Posts.clear();
                            for (DocumentSnapshot userSnap : value.getDocuments()){
                                HomeModel post = userSnap.toObject(HomeModel.class);
                                post.setTimeStamp(userSnap.getId());


                                        if (post.getUserID().equals(user_ID)) {
                                            Posts.add(post);
                                        }
                            }
                            Log.e("whatPosts", "" + JoinedPosts.size());
                            slimAdapter.updateData(Posts);
                            myCompetitionsSlimAdapter.updateData(Posts);
                        }
                    }
                });
    }

    private void getJoinedPosts(){
        FirebaseFirestore.getInstance().collection("Joined").whereEqualTo("UserID",user_ID)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null){
                            Log.e("JobsError",error.getMessage());
                        }

                        if (value != null){
                            JoinedPosts.clear();
                            for (DocumentSnapshot snap : value.getDocuments()){
                                LeaderBoardModel joined = snap.toObject(LeaderBoardModel.class);

                                FirebaseFirestore.getInstance().collection("Posts")
                                        .addSnapshotListener(new EventListener<QuerySnapshot>() {
                                            @Override
                                            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                                                if (error != null){
                                                    Log.e("JobsError",error.getMessage());
                                                }
                                                if (value != null){

                                                    for (DocumentSnapshot userSnap : value.getDocuments()){
                                                        HomeModel post = userSnap.toObject(HomeModel.class);
                                                        post.setTimeStamp(userSnap.getId());

                                                        if (joined.getClassID().equals(post.getTimeStamp())){

                                                            JoinedPosts.add(post);
                                                            Log.e("ThePostIs",""+ joined.getClassID());

                                                        }
                                                    }
                                                }
                                            }
                                        });
                            }
                            joinedCompetitionsSlimAdapter.updateData(JoinedPosts);
                        }
                    }
                });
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
                            nameTextView.setText(Users.getName());
                            if (Users.getImageUrl() != null) {
                                Glide.with(getApplicationContext()).load(Users.getImageUrl()).into(profileImageView);
                            }
                        }
                    }
                });
    }
}