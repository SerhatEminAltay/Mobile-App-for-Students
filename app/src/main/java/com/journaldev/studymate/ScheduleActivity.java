package com.journaldev.studymate;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class ScheduleActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navView;
    ActionBarDrawerToggle toggle;
    LinearLayout layoutSchedule;
    Button btnBackHome;
    DatabaseReference lessonsRef;
    String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        lessonsRef = FirebaseDatabase.getInstance().getReference("lessons");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        layoutSchedule = findViewById(R.id.layoutSchedule);
        btnBackHome = findViewById(R.id.btnBackHome);

        currentUserEmail = getIntent().getStringExtra("user_email");

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            Intent intent;
            if (id == R.id.nav_home) {
                intent = new Intent(this, HomeActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_profile) {
                intent = new Intent(this, ProfileActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_lessons) {
                intent = new Intent(this, ListActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_exams) {
                intent = new Intent(this, ExamActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_question_share) {
                intent = new Intent(this, QuestionShareActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_logout) {
                intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(ScheduleActivity.this, HomeActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
            finish();
        });

        loadLessonsFromFirebase();
    }

    private void loadLessonsFromFirebase() {
        lessonsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                layoutSchedule.removeAllViews();

                Map<String, List<Lesson>> dayMap = new LinkedHashMap<>();
                String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
                for (String day : days) {
                    dayMap.put(day, new ArrayList<>());
                }

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Lesson lesson = ds.getValue(Lesson.class);
                    if (lesson != null && dayMap.containsKey(lesson.day)) {
                        dayMap.get(lesson.day).add(lesson);
                    }
                }

                displaySchedule(dayMap, days);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ScheduleActivity.this, "Failed to load lessons: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displaySchedule(Map<String, List<Lesson>> dayMap, String[] days) {
        for (int i = 0; i < days.length; i++) {
            String day = days[i];
            List<Lesson> lessons = dayMap.get(day);

            TextView tvDay = new TextView(this);
            tvDay.setText(day);
            tvDay.setTextSize(20);
            tvDay.setTextColor(Color.parseColor("#3F51B5"));
            tvDay.setPadding(0, 24, 0, 8);
            layoutSchedule.addView(tvDay);

            if (lessons != null && !lessons.isEmpty()) {
                sortByTime(lessons);
                for (Lesson lesson : lessons) {
                    String displayText = "• " + lesson.name + " - " + lesson.code + " (" + lesson.day + ", " + lesson.time + ")";
                    TextView tvLesson = new TextView(this);
                    tvLesson.setText(displayText);
                    tvLesson.setTextSize(16);
                    tvLesson.setPadding(32, 4, 0, 4);
                    layoutSchedule.addView(tvLesson);
                }
            }

            if (i < days.length - 1) {
                View space = new View(this);
                LinearLayout.LayoutParams spaceParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 32);
                layoutSchedule.addView(space, spaceParams);
            }
        }
    }

    private void sortByTime(List<Lesson> list) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        list.sort(Comparator.comparing(lesson -> {
            try {
                return sdf.parse(extractStartTime(lesson.time));
            } catch (ParseException e) {
                return new Date(0);
            }
        }));
    }

    private String extractStartTime(String timeRange) {
        try {
            int dash = timeRange.indexOf('-');
            return timeRange.substring(0, dash).trim();
        } catch (Exception e) {
            return "";
        }
    }

    public static class Lesson {
        public String name;
        public String code;
        public String day;
        public String time;

        public Lesson() {}
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return toggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item);
    }
}
