package com.redshark;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import net.idik.lib.slimadapter.SlimAdapter;
import net.idik.lib.slimadapter.SlimInjector;
import net.idik.lib.slimadapter.viewinjector.IViewInjector;

import java.util.ArrayList;
import java.util.List;

public class OtherUserProfileActivity extends AppCompatActivity {

    String selected = "Classes";
    ImageView classes, competitions;
    RecyclerView recyclerView, myCompetitionsRecyclerView, joinedCompetitionsRecyclerView;
    SlimAdapter slimAdapter, myCompetitionsSlimAdapter, joinedCompetitionsSlimAdapter;
    TextView deleteHeaderText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_user_profile);
        findViewById(R.id.backImageView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        findViewById(R.id.editProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(OtherUserProfileActivity.this, EditProfileActivity.class));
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
        classes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!selected.equalsIgnoreCase("Classes")) {
                    selected = "Classes";
                    classes.setImageResource(R.drawable.classes_sel);
                    competitions.setImageResource(R.drawable.competitions_unsel);
                    findViewById(R.id.classesGroup).setVisibility(View.VISIBLE);
                    findViewById(R.id.competitionsScrollView).setVisibility(View.GONE);
                    slimAdapter.notifyDataSetChanged();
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
                    slimAdapter.notifyDataSetChanged();
                }
            }
        });
        recyclerView = findViewById(R.id.recyclerView);
        slimAdapter = SlimAdapter.create()
                .register(R.layout.item_my_classes, new SlimInjector<String>() {
                    @Override
                    public void onInject(String data, IViewInjector injector) {
                        injector.clicked(R.id.itemLayout, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(OtherUserProfileActivity.this, ClassDetailActivity.class));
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
        List<Object> data = new ArrayList<>();
        data.add("");
        data.add("");
        data.add("");
        data.add("");
        slimAdapter.updateData(data);

        myCompetitionsRecyclerView = findViewById(R.id.myCompetitionsRecyclerView);
        myCompetitionsSlimAdapter = SlimAdapter.create()
                .register(R.layout.item_my_competitions, new SlimInjector<String>() {
                    @Override
                    public void onInject(String data, IViewInjector injector) {
                        injector.clicked(R.id.itemLayout, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(OtherUserProfileActivity.this, ClassDetailActivity.class));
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
        myCompetitionsSlimAdapter.updateData(data);

        joinedCompetitionsRecyclerView = findViewById(R.id.joinedCompetitionsRecyclerView);
        joinedCompetitionsSlimAdapter = SlimAdapter.create()
                .register(R.layout.item_joined_competitions, new SlimInjector<String>() {
                    @Override
                    public void onInject(String data, IViewInjector injector) {
                        injector.clicked(R.id.itemLayout, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(OtherUserProfileActivity.this, ClassDetailActivity.class));
                            }
                        });
                        injector.clicked(R.id.startImageView, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                startActivity(new Intent(OtherUserProfileActivity.this, MapActivity.class));
                            }
                        });
                    }
                })
                .attachTo(joinedCompetitionsRecyclerView);
        joinedCompetitionsSlimAdapter.updateData(data);
    }
}