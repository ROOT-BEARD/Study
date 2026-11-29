package com.example.study.Pages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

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
import com.example.study.Services.AuthService;
import com.example.study.Services.SetService;
import com.example.study.Adapters.cardOverviewAdapter;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class SetOverviewActivity extends AppCompatActivity {

    private FirebaseUser user;
    private Button addButton, createButton;
    private ConstraintLayout popOver;
    private EditText nameText;
    private View backgroundTint;
    private final SetService setService = new SetService();
    private final AuthService authService = new AuthService();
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

        backgroundTint = findViewById(R.id.viewBackgroundTint);
        addButton = findViewById(R.id.buttonAdd);
        createButton = findViewById(R.id.buttonCreate);
        popOver = findViewById(R.id.constraintAddPopover);
        nameText = findViewById(R.id.editTextName);

        addButton.setOnClickListener(v->openPopOver());

        backgroundTint.setOnClickListener(v->closePopOver());

        createButton.setOnClickListener(v->handleAddSet());

        user = authService.getCurrentUser();
        getSets();
    }

    private void handleAddSet() {
        if(user == null){
            displayMessage("MUST SIGN IN TO CREATE SET");
            return;
        }
        if(!nameText.getText().toString().isEmpty()){
            Database.Set newSet = new Database.Set(nameText.getText().toString(), user.getUid());
            setService.addSet(newSet);
        }
        closePopOver();
        getSets();
    }

    private void closePopOver() {
        backgroundTint.setVisibility(View.GONE);
        popOver.setVisibility(View.GONE);
    }

    private void openPopOver() {
        backgroundTint.setVisibility(View.VISIBLE);
        popOver.setVisibility(View.VISIBLE);
    }

    private void displayMessage(String message){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void getSets(){
        if(user == null) return;
        setService.getSets(user.getUid(), new SetService.onSetCallback() {
            @Override
            public void onLoaded(List<Database.Set> sets) {
                setList = sets;

                RecyclerView recyclerView = findViewById(R.id.RecyclerViewSets);
                recyclerView.setLayoutManager(new GridLayoutManager(SetOverviewActivity.this, 2));

                setOverviewAdapter adapter = new setOverviewAdapter(setList, new setOverviewAdapter.OnSetClickListener() {
                    @Override
                    public void onSetClick(Database.Set set, int position) {
                        Intent intent = new Intent(getApplicationContext(), CardOverviewActivity.class);
                        intent.putExtra("SetId", set.id);
                        intent.putExtra("SetName", set.set_name);
                        startActivity(intent);
                        finish();
                    }
                });
                recyclerView.setAdapter(adapter);
            }
        });
    }
}