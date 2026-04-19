package com.redshark;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import net.idik.lib.slimadapter.SlimAdapter;
import net.idik.lib.slimadapter.SlimInjector;
import net.idik.lib.slimadapter.viewinjector.IViewInjector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TrainingFragment extends Fragment {

    RecyclerView recyclerView;
    SlimAdapter slimAdapter;
    ImageView newLiveClasses, recordedClasses;
    String selected = "New";
    public static TextView minutesTextView;
    HomeModel homeModel;
    CountDownTimer countDown;
    ImageView headerImageView;
    TextView objectiveTextView,nameDateTextView,timeTextView;
    List<HomeModel> LiveClass = new ArrayList<>();
    List<RecordedClassModel> Recorded = new ArrayList<>();
    List<Object> data = new ArrayList<>();
    String differentiate = "LiveClass";
    List<HomeModel> free = new ArrayList<>();
    boolean isRunning = false;
    public TrainingFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_training, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        minutesTextView = view.findViewById(R.id.minutesTextView);
        objectiveTextView = view.findViewById(R.id.objectiveTextView);
        nameDateTextView = view.findViewById(R.id.nameDateTextView);
        timeTextView = view.findViewById(R.id.timeTextView);
        headerImageView = view.findViewById(R.id.headerImageView);
        newLiveClasses = view.findViewById(R.id.newLiveClasses);
        recordedClasses = view.findViewById(R.id.recordedClasses);
        newLiveClasses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!selected.equalsIgnoreCase("New")) {
                    selected = "New";
                    differentiate = "LiveClass";
                    newLiveClasses.setImageResource(R.drawable.new_live_classes_sel);
                    recordedClasses.setImageResource(R.drawable.recorded_classes_unsel);
                    getLiveClass();
                    getStartsIn();
                    if (isRunning == true) {
                        countDown.cancel();
                    }
                }
            }
        });
        recordedClasses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!selected.equalsIgnoreCase("Record")) {
                    selected = "Record";
                    differentiate = "RecordedClass";
                    newLiveClasses.setImageResource(R.drawable.new_live_classes_unsel);
                    recordedClasses.setImageResource(R.drawable.recorded_classes_sel);
                    getRecordedClass();
                    getStartsIn();
                    if (isRunning == true) {
                        countDown.cancel();
                    }
                }
            }
        });
        recyclerView = view.findViewById(R.id.recyclerView);
        slimAdapter = SlimAdapter.create()
                .register(R.layout.item_new_classes, new SlimInjector<HomeModel>() {
                    @Override
                    public void onInject(HomeModel data, IViewInjector injector) {

                        injector.text(R.id.detailTextView,data.getTitle());
                        injector.text(R.id.nameDateTextView, data.getDate());
                        ImageView LiveImageView = (ImageView) injector.findViewById(R.id.LiveImageView);
                        Glide.with(getActivity()).load(data.getImageUrl()).into(LiveImageView);
                    }
                })
                .register(R.layout.item_recorded_classes, new SlimInjector<RecordedClassModel>() {
                    @Override
                    public void onInject(RecordedClassModel data, IViewInjector injector) {

                        long currentTime = System.currentTimeMillis();

                        long dueTime = data.getRemaintimeStamp();

                        long timeStamp = dueTime - currentTime;

                        CountDownTimer RecordedcountDown = new CountDownTimer(timeStamp, 1000) {
                            @Override
                            public void onTick(long millisUntilFinished) {
                                long millis = millisUntilFinished;
                                String hms = String.format("%02d:%02d:%02d:%02d",
                                        TimeUnit.HOURS.toDays(TimeUnit.MILLISECONDS.toHours(millis)),
                                        (TimeUnit.MILLISECONDS.toHours(millis) -
                                                TimeUnit.DAYS.toHours(TimeUnit.MILLISECONDS.toDays(millis))),
                                        (TimeUnit.MILLISECONDS.toMinutes(millis) -
                                                TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis))), (TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millis))));
                                injector.text(R.id.remainingTime, hms);
                            }
                            @Override
                            public void onFinish() {
                                /*clearing all fields and displaying countdown finished message */
                                injector.text(R.id.remainingTime, "Count down completed");
                            }
                        }.start();
                        injector.text(R.id.detailTextView,data.getTitle());
                        injector.text(R.id.nameDateTextView, data.getTitle());
                        ImageView RecordedImageView = (ImageView) injector.findViewById(R.id.RecordedImageView);
                        Glide.with(getActivity()).load(data.getImageUrl()).into(RecordedImageView);
                    }
                })
                .attachTo(recyclerView);
        getLiveClass();
        getStartsIn();
    }
    public void getLiveClass(){

        FirebaseFirestore.getInstance().collection("LiveClass")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null){
                            Log.e("JobsError",error.getMessage());
                        }

                        if (value != null){
                            LiveClass.clear();
                            for (DocumentSnapshot userSnap : value.getDocuments()){
                                HomeModel post = new HomeModel();
                                Log.e("yesJOBmodel",""+userSnap);
                                if (userSnap.get("RemaintimeStamp") != null){
                                    post.setRemaintimeStamp((Long) userSnap.get("RemaintimeStamp"));
                                }

                                post.setTitle(userSnap.get("title").toString());
                                post.setDate(userSnap.get("date").toString());
                                post.setImageUrl(userSnap.get("imageUrl").toString());

                                LiveClass.add(post);
                            }
                            slimAdapter.updateData(LiveClass);
                            slimAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    public void getRecordedClass(){
        FirebaseFirestore.getInstance().collection("RecordedClass")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null){
                            Log.e("JobsError",error.getMessage());
                        }

                        if (value != null){
                            Recorded.clear();
                            for (DocumentSnapshot userSnap : value.getDocuments()){
                                RecordedClassModel post = new RecordedClassModel();
                                post.setRemaintimeStamp((Long) userSnap.get("RemaintimeStamp"));
                                post.setTitle(userSnap.get("title").toString());
                                post.setDate(userSnap.get("date").toString());
                                post.setImageUrl(userSnap.get("imageUrl").toString());
                                Log.e("yesJOBmodel",""+post.getDate());


                                Recorded.add(post);
                            }
                            slimAdapter.updateData(Recorded);
                            slimAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }
    private void getStartsIn() {
        FirebaseFirestore.getInstance().collection(differentiate)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Log.e("JobsError", error.getMessage());
                        }

                        if (value != null) {
                            long lastTimeDifference = 0;
                            String postID = "";
                            for (DocumentSnapshot userSnap : value.getDocuments()) {
                                HomeModel post = userSnap.toObject(HomeModel.class);
                                post.setTimeStamp(userSnap.getId());
                                Log.e("yesJOBmodel12", "" + post.getRemaintimeStamp());
                                Log.e("whatspoiuuyt", "" + post.getTitle());

                                long currentTime = System.currentTimeMillis();
                                long dueTime = post.getRemaintimeStamp();
                                long timeDifference = dueTime - currentTime;

                                Log.e("timestampis", " " + timeDifference);

                                free.clear();

                                free.add(post);

                                if (lastTimeDifference == 0) {
                                    lastTimeDifference = timeDifference;
                                    postID = post.getTimeStamp();

                                }
                                if (free.size() == 1){
                                    homeModel = post;
                                }
                                if (lastTimeDifference > timeDifference) {
                                    postID = post.getTimeStamp();
                                    lastTimeDifference = timeDifference;
                                    Log.e("whichPosts", "" + postID + " " + lastTimeDifference);
                                    homeModel = post;
                                }

                            }
                            if (homeModel != null) {

                                Log.e("thepost", "" + homeModel.getTitle());
                                objectiveTextView.setText(homeModel.getTitle());
                                FirebaseFirestore.getInstance().collection("Users")
                                        .document(homeModel.getUserID()).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                    @Override
                                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                                        UserModel user = documentSnapshot.toObject(UserModel.class);
                                        nameDateTextView.setText(user.getName() + " , " + homeModel.getDate());
                                    }
                                });

                                long time = lastTimeDifference;
                                getDurationBreakdown(time);

                                minutesTextView.setText(getDurationBreakdown(time));

                                countDown = new CountDownTimer(lastTimeDifference, 1000) {
                                    @Override
                                    public void onTick(long millisUntilFinished) {
                                        long millis = millisUntilFinished;
                                        isRunning = true;
                                        String hms = String.format("%02d:%02d:%02d:%02d",
                                                TimeUnit.HOURS.toDays(TimeUnit.MILLISECONDS.toHours(millis)),
                                                (TimeUnit.MILLISECONDS.toHours(millis) -
                                                        TimeUnit.DAYS.toHours(TimeUnit.MILLISECONDS.toDays(millis))),
                                                (TimeUnit.MILLISECONDS.toMinutes(millis) -
                                                        TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis))), (TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millis))));
                                        timeTextView.setText(hms);//set text
                                    }
                                    @Override
                                    public void onFinish() {
                                        /*clearing all fields and displaying countdown finished message          */
                                        isRunning = false;
                                        timeTextView.setText("Count down completed");
                                    }
                                }.start();

                                Glide.with(getActivity()).load(homeModel.getImageUrl()).into(headerImageView);
                            }
                        }
                    }

                });
    }
    public static String getDurationBreakdown(long millis) {
        if(millis < 0) {
            minutesTextView.setText("Competition Overdue");
        }

        long days = TimeUnit.MILLISECONDS.toDays(millis);
        millis -= TimeUnit.DAYS.toMillis(days);
        long hours = TimeUnit.MILLISECONDS.toHours(millis);
        millis -= TimeUnit.HOURS.toMillis(hours);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        millis -= TimeUnit.MINUTES.toMillis(minutes);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis);

        StringBuilder sb = new StringBuilder(64);
        sb.append(days);
        sb.append(" Days ");
        sb.append(hours);
        sb.append(" Hours ");
        sb.append(minutes);
        sb.append(" Minutes ");
        sb.append(seconds);
        sb.append(" Seconds");

        return(sb.toString());
    }

}