package com.example.study.Pages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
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
    private Button addButton, createButton, backButton, pleaseSignInButton;
    private ConstraintLayout popOver;
    private EditText nameText;
    private View backgroundTint;
    private final SetService setService = new SetService();
    private final AuthService authService = new AuthService();
    private List<Database.Set> setList = new ArrayList<>();
    private FrameLayout loadingFrame;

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
        //get the current user
        user = authService.getCurrentUser();
        //set up ui and get sets
        setUiComponents();

        //set the loading frame to be visible
        loadingFrame.setVisibility(View.VISIBLE);
        pleaseSignInButton.setVisibility(View.GONE);

        if(user != null){
            getSets();
        } else {
            pleaseSignInButton.setVisibility(View.VISIBLE);
        }
    }

    //gets the components from the XML and sets up on click listeners
    private void setUiComponents() {
        loadingFrame = findViewById(R.id.frameLoadingScreen);
        backgroundTint = findViewById(R.id.viewBackgroundTint);
        addButton = findViewById(R.id.buttonAdd);
        createButton = findViewById(R.id.buttonCreate);
        popOver = findViewById(R.id.constraintAddPopover);
        nameText = findViewById(R.id.editTextName);
        backButton = findViewById(R.id.buttonBack);
        pleaseSignInButton = findViewById(R.id.buttonPleaseSignIn);

        //set on click listeners
        pleaseSignInButton.setOnClickListener(v->{
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
        addButton.setOnClickListener(v->openPopOver());
        backgroundTint.setOnClickListener(v->closePopOver());
        createButton.setOnClickListener(v->handleAddSet());
        backButton.setOnClickListener(v->{
            startActivity(new Intent(this, MainActivity.class));
        });
    }
    //adds a set
    private void handleAddSet() {
        //if user is not signed in, display error message and return
        if(user == null){
            displayMessage("MUST SIGN IN TO CREATE SET");
            return;
        }
        //if the inputted name is not empty, add the set to the database
        if(!nameText.getText().toString().isEmpty()){
            Database.Set newSet = new Database.Set(nameText.getText().toString().trim(), user.getUid());
            setService.addSet(newSet);
        }
        //close the popover
        closePopOver();
        // get the updated list of sets
        getSets();
    }

    //sets the visibility of the popover and background tint to gone
    private void closePopOver() {
        backgroundTint.setVisibility(View.GONE);
        popOver.setVisibility(View.GONE);
    }

    //sets the visibility of the popover and background tint to visible
    private void openPopOver() {
        backgroundTint.setVisibility(View.VISIBLE);
        popOver.setVisibility(View.VISIBLE);
    }

    //displays a toast message with the passed in message string
    private void displayMessage(String message){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }


    //get the sets
    private void getSets(){
        // return if there are no user
        if(user == null) return;
        // get the sets by the users id
        setService.getSets(user.getUid(), new SetService.onSetCallback() {
            /*
            * when the sets are loaded, get the recyclerView, set it to grid with a span of 2,
            * and create an adapter instance for the setOverview
            * */
            @Override
            public void onLoaded(List<Database.Set> sets) {
                setList = sets;

                RecyclerView recyclerView = findViewById(R.id.RecyclerViewSets);
                recyclerView.setLayoutManager(new GridLayoutManager(SetOverviewActivity.this, 2));

                //set the loading frame to be gone
                loadingFrame.setVisibility(View.GONE);


                setOverviewAdapter adapter = new setOverviewAdapter(setList, new setOverviewAdapter.OnSetClickListener() {
                    //set the onclick listener for each card
                    @Override
                    public void onSetClick(Database.Set set, int position) {
                        //create a cardOverviewActivity intent
                        Intent intent = new Intent(getApplicationContext(), CardOverviewActivity.class);
                        //put the set id and name as extra
                        intent.putExtra("SetId", set.id);
                        intent.putExtra("SetName", set.set_name);
                        //start the new activity, and finish this one
                        startActivity(intent);
                        finish();
                    }
                });
                //set the adapter for the recycler view
                recyclerView.setAdapter(adapter);
            }
        });
    }
}