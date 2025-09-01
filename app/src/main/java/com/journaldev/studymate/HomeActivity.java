package com.journaldev.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private ActionBarDrawerToggle toggle;
    private TextView tvWelcome;
    private Button btnProfile, btnAddLesson, btnLogout, btnSchedule, btnExams, btnQuestionShare;
    private DatabaseReference usersRef;
    private String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        usersRef = FirebaseDatabase.getInstance().getReference("users");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvWelcome = findViewById(R.id.tvWelcome);

        currentUserEmail = getIntent().getStringExtra("user_email");
        if (currentUserEmail == null) {
            currentUserEmail = getSharedPreferences("user", MODE_PRIVATE).getString("email", null);
        }

        String intentFullName = getIntent().getStringExtra("user_name");

        if (intentFullName != null && !intentFullName.isEmpty()) {
            tvWelcome.setText("Welcome, " + intentFullName);
        } else if (currentUserEmail != null && !currentUserEmail.isEmpty()) {
            fetchAndDisplayUserName();
        } else {
            tvWelcome.setText("Welcome");
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {

            } else if (id == R.id.nav_lessons) {
                Intent intent = new Intent(this, ListActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_schedule) {
                Intent intent = new Intent(this, ScheduleActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_exams) {
                Intent intent = new Intent(this, ExamActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_question_share) {
                Intent intent = new Intent(this, QuestionShareActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_logout) {
                Intent logoutIntent = new Intent(this, LoginActivity.class);
                logoutIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(logoutIntent);
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });

        btnProfile = findViewById(R.id.btnProfile);
        btnAddLesson = findViewById(R.id.btnAddLesson);
        btnSchedule = findViewById(R.id.btnSchedule);
        btnLogout = findViewById(R.id.btnLogout);
        btnExams = findViewById(R.id.btnExams);
        btnQuestionShare = findViewById(R.id.btnQuestionShare);

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
        });

        btnAddLesson.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ListActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
        });
        btnSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ScheduleActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
        });
        btnExams.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ExamActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
        });
        btnQuestionShare.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, QuestionShareActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
        });
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserEmail == null) {
            currentUserEmail = getIntent().getStringExtra("user_email");
            if (currentUserEmail == null) {
                currentUserEmail = getSharedPreferences("user", MODE_PRIVATE).getString("email", null);
            }
        }
        if (currentUserEmail != null) {
            fetchAndDisplayUserName();
        }
    }

    private void fetchAndDisplayUserName() {
        usersRef.orderByChild("email").equalTo(currentUserEmail)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot userSnap : snapshot.getChildren()) {
                                String name = userSnap.child("name").getValue(String.class);
                                String surname = userSnap.child("surname").getValue(String.class);
                                String fullName = (name != null ? name : "") + " " + (surname != null ? surname : "");
                                tvWelcome.setText("Welcome, " + fullName.trim());
                                break;
                            }
                        } else {
                            tvWelcome.setText("Welcome");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        tvWelcome.setText("Welcome");
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return toggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item);
    }
}
