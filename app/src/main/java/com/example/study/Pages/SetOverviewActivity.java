package com.example.study.Pages;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.study.Adapters.setOverviewAdapter;
import com.example.study.Database.Database;
import com.example.study.R;
import com.example.study.Services.SetService;
import com.example.study.Adapters.cardOverviewAdapter;

import java.util.ArrayList;
import java.util.List;

public class SetOverviewActivity extends AppCompatActivity {

    private Button addButton, createButton;
    private ConstraintLayout popOver;
    private EditText nameText;
    private final SetService setService = new SetService();
    private List<Database.Set> setList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_set_overview);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addButton = findViewById(R.id.buttonAdd);
        createButton = findViewById(R.id.buttonCreate);
        popOver = findViewById(R.id.constraintAddPopover);
        nameText = findViewById(R.id.editTextName);

        addButton.setOnClickListener(v->{
            popOver.setVisibility(View.VISIBLE);
        });

        createButton.setOnClickListener(v->{
            if(!nameText.getText().toString().isEmpty()){
                Database.Set newSet = new Database.Set(nameText.getText().toString(), "0");
                setService.addSet(newSet);
            }
            popOver.setVisibility(View.GONE);
            getSets();
        });

        getSets();
    }

    private void getSets(){
        setService.getSets("0", new SetService.onSetCallback() {
            @Override
            public void onLoaded(List<Database.Set> sets) {
                setList = sets;

                RecyclerView recyclerView = findViewById(R.id.RecyclerViewSets);
                recyclerView.setLayoutManager(new GridLayoutManager(SetOverviewActivity.this, 2));

                setOverviewAdapter adapter = new setOverviewAdapter(setList);
                recyclerView.setAdapter(adapter);
            }
        });
    }
}