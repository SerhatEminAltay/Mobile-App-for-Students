package com.journaldev.studymate;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ListActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navView;
    ActionBarDrawerToggle toggle;

    EditText etLessonName, etLessonCode, etLessonTime, etFinalWeight, etMidtermWeight, etQuizWeight, etLabWeight;
    Spinner spinnerDay;
    Button btnSaveLesson, btnBackToHome;
    ListView listViewLessons;
    ArrayList<Lesson> lessonList;
    LessonAdapter adapter;
    DatabaseReference lessonsRef;
    String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        lessonsRef = FirebaseDatabase.getInstance().getReference("lessons");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        currentUserEmail = getIntent().getStringExtra("user_email");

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
            } else if (id == R.id.nav_schedule) {
                intent = new Intent(this, ScheduleActivity.class);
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


        etLessonName = findViewById(R.id.etLessonName);
        etLessonCode = findViewById(R.id.etLessonCode);
        etLessonTime = findViewById(R.id.etLessonTime);
        spinnerDay = findViewById(R.id.spinnerDay);
        btnSaveLesson = findViewById(R.id.btnSaveLesson);
        btnBackToHome = findViewById(R.id.btnBackToHome);
        listViewLessons = findViewById(R.id.listViewLessons);
        etFinalWeight = findViewById(R.id.etFinalWeight);
        etMidtermWeight = findViewById(R.id.etMidtermWeight);
        etQuizWeight = findViewById(R.id.etQuizWeight);
        etLabWeight = findViewById(R.id.etLabWeight);

        lessonList = new ArrayList<>();
        adapter = new LessonAdapter(this, lessonList);
        listViewLessons.setAdapter(adapter);

        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(spinnerAdapter);

        btnSaveLesson.setOnClickListener(v -> {
            String name = etLessonName.getText().toString().trim();
            String code = etLessonCode.getText().toString().trim();
            String time = etLessonTime.getText().toString().trim();
            String day = spinnerDay.getSelectedItem().toString();

            String wFinal = etFinalWeight.getText().toString().trim();
            String wMidterm = etMidtermWeight.getText().toString().trim();
            String wQuiz = etQuizWeight.getText().toString().trim();
            String wLab = etLabWeight.getText().toString().trim();

            if (name.isEmpty() || code.isEmpty() || time.isEmpty() ||
                    wFinal.isEmpty() || wMidterm.isEmpty() || wQuiz.isEmpty() || wLab.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields!", Toast.LENGTH_SHORT).show();
            } else {
                String key = lessonsRef.push().getKey();

                Map<String, Object> lessonData = new HashMap<>();
                lessonData.put("name", name);
                lessonData.put("code", code);
                lessonData.put("time", time);
                lessonData.put("day", day);

                Map<String, Object> weights = new HashMap<>();
                weights.put("finalWeight", Float.parseFloat(wFinal));
                weights.put("midtermWeight", Float.parseFloat(wMidterm));
                weights.put("quizWeight", Float.parseFloat(wQuiz));
                weights.put("labWeight", Float.parseFloat(wLab));

                lessonData.put("weights", weights);

                if (key != null) {
                    lessonsRef.child(key).setValue(lessonData).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Lesson added", Toast.LENGTH_SHORT).show();
                            etLessonName.setText("");
                            etLessonCode.setText("");
                            etLessonTime.setText("");
                            etFinalWeight.setText("");
                            etMidtermWeight.setText("");
                            etQuizWeight.setText("");
                            etLabWeight.setText("");
                        } else {
                            Toast.makeText(this, "Failed to add lesson", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });

        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(ListActivity.this, HomeActivity.class);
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
                lessonList.clear();
                for (DataSnapshot lessonSnap : snapshot.getChildren()) {
                    String key = lessonSnap.getKey();
                    Lesson lesson = lessonSnap.getValue(Lesson.class);
                    if (lesson != null) {
                        lesson.key = key;
                        lessonList.add(lesson);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ListActivity.this, "Failed to load lessons: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    static class Lesson {
        public String key;
        public String name;
        public String code;
        public String day;
        public String time;
        public Weights weights;

        public Lesson() {}

        @Override
        public String toString() {
            return name + " - " + code + " (" + day + ", " + time + ")";
        }
    }

    static class Weights {
        public float finalWeight;
        public float midtermWeight;
        public float quizWeight;
        public float labWeight;

        public Weights() {}
    }

    class LessonAdapter extends ArrayAdapter<Lesson> {
        Context context;
        ArrayList<Lesson> data;

        LessonAdapter(Context context, ArrayList<Lesson> data) {
            super(context, R.layout.remove_item_lesson, data);
            this.context = context;
            this.data = data;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View item = LayoutInflater.from(context).inflate(R.layout.remove_item_lesson, parent, false);

            TextView tvLessonItem = item.findViewById(R.id.tvLessonItem);
            TextView btnDeleteLesson = item.findViewById(R.id.btnDeleteLesson);

            Lesson lesson = data.get(position);
            tvLessonItem.setText(lesson.toString());

            btnDeleteLesson.setOnClickListener(v -> {
                lessonsRef.child(lesson.key).removeValue().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(context, "Lesson removed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Failed to remove lesson", Toast.LENGTH_SHORT).show();
                    }
                });
            });

            return item;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return toggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item);
    }
}
