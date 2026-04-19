package com.redshark;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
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

public class LeaderboardFragment extends Fragment {

    RecyclerView recyclerView;
    SlimAdapter slimAdapter;
    List<HomeModel> Posts = new ArrayList<>();
    List<HomeModel> JoinedP = new ArrayList<>();
    ArrayList<String> joined = new ArrayList();
    String user_ID = FirebaseAuth.getInstance().getCurrentUser().getUid();
    String ClassID;
    public LeaderboardFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_leaderboard, container, false);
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
        recyclerView = view.findViewById(R.id.recyclerView);
        slimAdapter = SlimAdapter.create();
        slimAdapter.register(R.layout.item_date, new SlimInjector<String>() {
            @Override
            public void onInject(String data, IViewInjector injector) {
            }
        });
        slimAdapter.register(R.layout.item_leaderboard, new SlimInjector<HomeModel>() {
            @Override
            public void onInject(HomeModel data, IViewInjector injector) {
                injector.text(R.id.detailTextView, data.getTitle());
                injector.text(R.id.distanceTextView, data.getDistance());

            }
        });
        slimAdapter.attachTo(recyclerView);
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
                                joined.clear();



                                if (user_ID.equals(post.getUserID())) {
                                    Posts.add(post);
                                }

                            slimAdapter.updateData(Posts);
                            slimAdapter.notifyDataSetChanged();
                        }
                    }
                    }
                });
    }

}