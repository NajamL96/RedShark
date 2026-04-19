package com.redshark;

import static com.facebook.FacebookSdk.getApplicationContext;
import static com.redshark.BottomBarActivity.differentiate;
import static com.redshark.BottomBarActivity.filterApplyImageView;
import static com.redshark.BottomBarActivity.filterGroup;
import static com.redshark.BottomBarActivity.from;
import static com.redshark.BottomBarActivity.gender;
import static com.redshark.BottomBarActivity.to;
import static com.redshark.R.id.included;
import static com.redshark.R.id.loginEmail;
import static com.redshark.R.id.postImageView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import net.idik.lib.slimadapter.SlimAdapter;
import net.idik.lib.slimadapter.SlimInjector;
import net.idik.lib.slimadapter.viewinjector.IViewInjector;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    RecyclerView recyclerView;
    SlimAdapter slimAdapter;
    String joinClassid;
    String joinUSerID;
    public static HomeFragment staticHomeFragment;
    List<HomeModel> Posts = new ArrayList<>();
    ArrayList Likes = new ArrayList();
    String userName;
    String user_ID = FirebaseAuth.getInstance().getCurrentUser().getUid();
    ImageView waterbikeEnjoyImageView,waterbikeFitnessImageView;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    ArrayList<String> Liked,joinedUsers;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.chooseBikeBG).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                BottomBarActivity.chooseBikeGroup.setVisibility(View.VISIBLE);
            }
        });
        filterApplyImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                filterGroup.setVisibility(View.GONE);

                getPosts();

            }
        });
        recyclerView = view.findViewById(R.id.recyclerView);
        slimAdapter = SlimAdapter.create()
                .register(R.layout.item_home_post, new SlimInjector<HomeModel>() {
                    @Override
                    public void onInject(HomeModel data, IViewInjector injector) {

                        injector.text(R.id.detailTextView, data.getTitle());
                        injector.text(R.id.dateTextView, data.getDate());
                        injector.text(R.id.timeTextView, data.getTime());
                        injector.text(R.id.distanceTextView,data.getDistance());
                        ImageView postImageView = (ImageView) injector.findViewById(R.id.postImageView);
                        Glide.with(getActivity()).load(data.getImageUrl()).into(postImageView);

                        String userID = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        FirebaseFirestore.getInstance().collection("Posts").document(data.getTimeStamp())
                                .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                HomeModel homeModel = documentSnapshot.toObject(HomeModel.class);
                                Log.e("userComing",""+ homeModel.getImageUrl());
                                // userName = homeModel.getName();
                                Likes = (ArrayList<String>) homeModel.getLikes();

                                if (Likes != null) {
                                    Log.e("whatINthis", "" + Likes.size());
                                    int likesNumber = Likes.size();

                                    injector.text(R.id.Liked, "" + likesNumber);

                                    if (Likes.contains(userID)) {
                                        injector.visibility(R.id.unselLikeImageView, View.GONE);
                                        injector.visibility(R.id.likeImageView, View.VISIBLE);
                                    } else {
                                        injector.visibility(R.id.unselLikeImageView, View.VISIBLE);
                                        injector.visibility(R.id.likeImageView, View.GONE);
                                    }
                                }
                            }

                        });

                        injector.clicked(R.id.unselLikeImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                //Map to add user to array
                                final Map<String, Object> addUserToArrayMap = new HashMap<>();
                                addUserToArrayMap.put("Likes", FieldValue.arrayUnion(userID));
                                injector.visibility(R.id.unselLikeImageView, View.GONE);
                                injector.visibility(R.id.likeImageView, View.VISIBLE);
                                FirebaseFirestore.getInstance().collection("Posts")
                                        .document(data.getTimeStamp())
                                        .set(addUserToArrayMap, SetOptions.merge())
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void aVoid) {

                                            }
                                        });
                            }
                        });


                        injector.clicked(R.id.likeImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                String userID = FirebaseAuth.getInstance().getCurrentUser().getUid();
                                final Map<String, Object> removeUserFromArrayMap = new HashMap<>();
                                removeUserFromArrayMap.put("Likes", FieldValue.arrayRemove(userID));
                                injector.visibility(R.id.unselLikeImageView, View.VISIBLE);
                                injector.visibility(R.id.likeImageView, View.GONE);
                                FirebaseFirestore.getInstance().collection("Posts")
                                        .document(data.getTimeStamp())
                                        .set(removeUserFromArrayMap, SetOptions.merge())
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void aVoid) {


                                            }
                                        });
                            }
                        });

                        if (data.getJoined() != null) {
                            joinedUsers = (ArrayList<String>) data.getJoined();
                            if (joinedUsers.contains(userID)) {

                                injector.visibility(R.id.joinClass, View.GONE);
                                injector.visibility(R.id.joined, View.VISIBLE);
                            }
                        }

                        injector.clicked(R.id.joinClass, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                //Map to add user to array
                                final Map<String, Object> addUserToArrayMap = new HashMap<>();
                                addUserToArrayMap.put("Joined", FieldValue.arrayUnion(userID));
                                injector.visibility(R.id.joinClass, View.GONE);
                                injector.visibility(R.id.joined, View.VISIBLE);
                                FirebaseFirestore.getInstance().collection("Posts")
                                        .document(data.getTimeStamp())
                                        .set(addUserToArrayMap, SetOptions.merge())
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void aVoid) {

                                            }
                                        });
                            }
                        });

                        FirebaseFirestore.getInstance().collection("Users").document(data.getUserID())
                                .get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                UserModel user = documentSnapshot.toObject(UserModel.class);
                                        Log.e("userComing",""+user.getImageUrl());

                                ImageView userImageView = (ImageView) injector.findViewById(R.id.userImageView);
                                Glide.with(getActivity()).load(user.getImageUrl()).into(userImageView);

                                injector.text(R.id.nameTextView,user.getName());
                            }
                        });

                        long time=Long.parseLong(data.getTimeStamp());
                        String timeAgo = TimeAgo.getTimeAgo(time);
                        injector.text(R.id.minuteAgoTextView,timeAgo);

                        injector.clicked(R.id.userImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(getActivity(), OtherUserProfileActivity.class));
                            }
                        });
                    }
                })
                .attachTo(recyclerView);


        BottomBarActivity.waterbikeEnjoyImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                differentiate = "waterBikeEnjoy";
                getPosts();
            }
        });
        BottomBarActivity.waterbikeFitnessImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                differentiate = "waterBikeFitness";
                getPosts();
            }
        });

        getPosts();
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
                                Log.e("genderiscoming",""+post.getTitle());
                                int num = Integer.parseInt(post.getAge());
                                Log.e("WhatISINnumber",""+ gender);

                                if (post.getGender().equals(gender)) {
                                    Log.e("WHICHpostIS",""+ post.getTitle());
                                    if (num >= from && num <= to) {
                                        Log.e("khan7856", "" + from);
                                        Log.e("khan7856", "" + to);
                                        Log.e("khan7856", "" + post.getAge());

                                        if (differentiate.equals("allPost")) {
                                            Posts.add(post);
                                            Log.e("differentPost", "posts");
                                        } else if (differentiate.equals("waterBikeEnjoy")) {
                                            if (post.isWaterBikeEnjoy()) {
                                                Posts.add(post);
                                                Log.e("differentPost", "waterBikeEnjoy");
                                            }
                                        } else if (differentiate.equals("waterBikeFitness")) {
                                            if (post.isWaterBikeFitness()) {
                                                Posts.add(post);
                                                Log.e("differentPost", "waterBikeFitness");
                                            }
                                        }
                                    }
                                }

                                if (gender.equals("AllPost")){

                                    if (differentiate.equals("allPost")) {
                                        Posts.add(post);
                                        Log.e("differentPost", "posts");
                                    } else if (differentiate.equals("waterBikeEnjoy")) {
                                        if (post.isWaterBikeEnjoy()) {
                                            Posts.add(post);
                                            Log.e("differentPost", "waterBikeEnjoy");
                                        }
                                    } else if (differentiate.equals("waterBikeFitness")) {
                                        if (post.isWaterBikeFitness()) {
                                            Posts.add(post);
                                            Log.e("differentPost", "waterBikeFitness");
                                        }
                                    }
                                }

                                if (post.getGender() == null){
                                    if (differentiate.equals("allPost")) {
                                        Posts.add(post);
                                        Log.e("differentPost", "posts");
                                    } else if (differentiate.equals("waterBikeEnjoy")) {
                                        if (post.isWaterBikeEnjoy()) {
                                            Posts.add(post);
                                            Log.e("differentPost", "waterBikeEnjoy");
                                        }
                                    } else if (differentiate.equals("waterBikeFitness")) {
                                        if (post.isWaterBikeFitness()) {
                                            Posts.add(post);
                                            Log.e("differentPost", "waterBikeFitness");
                                        }
                                    }
                                }
                            }
                            slimAdapter.updateData(Posts);
                            slimAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    static class TimeAgo {
        private static final int SECOND_MILLIS = 1000;
        private static final int MINUTE_MILLIS = 60 * SECOND_MILLIS;
        private static final int HOUR_MILLIS = 60 * MINUTE_MILLIS;
        private static final int DAY_MILLIS = 24 * HOUR_MILLIS;

        public static String getTimeAgo(long time) {
            if (time < 1000000000000L) {
                time *= 1000;
            }

            long now = System.currentTimeMillis();
            if (time > now || time <= 0) {
                return null;
            }


            final long diff = now - time;
            if (diff < MINUTE_MILLIS) {
                return "just now";
            } else if (diff < 2 * MINUTE_MILLIS) {
                return "a minute ago";
            } else if (diff < 50 * MINUTE_MILLIS) {
                return diff / MINUTE_MILLIS + " minutes ago";
            } else if (diff < 90 * MINUTE_MILLIS) {
                return "an hour ago";
            } else if (diff < 24 * HOUR_MILLIS) {
                return diff / HOUR_MILLIS + " hours ago";
            } else if (diff < 48 * HOUR_MILLIS) {
                return "yesterday";
            } else {
                return diff / DAY_MILLIS + " days ago";
            }
        }
    }
}