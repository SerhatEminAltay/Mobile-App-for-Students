package com.journaldev.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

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

import java.util.*;

public class ExamActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navView;
    ActionBarDrawerToggle toggle;
    LinearLayout layoutExams;
    Button btnBack;

    DatabaseReference lessonsRef;

    String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam);

        lessonsRef = FirebaseDatabase.getInstance().getReference("lessons");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        layoutExams = findViewById(R.id.layoutExams);
        btnBack = findViewById(R.id.btnBackToHome);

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
            } else if (id == R.id.nav_schedule) {
                intent = new Intent(this, ScheduleActivity.class);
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

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
            finish();
        });

        loadLessonsFromFirebase();
    }

    private void loadLessonsFromFirebase() {
        lessonsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                layoutExams.removeAllViews();

                Map<String, List<ListActivity.Lesson>> dayMap = new LinkedHashMap<>();
                String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
                for (String day : days) {
                    dayMap.put(day, new ArrayList<>());
                }

                for (DataSnapshot ds : snapshot.getChildren()) {
                    ListActivity.Lesson lesson = ds.getValue(ListActivity.Lesson.class);
                    if (lesson != null && dayMap.containsKey(lesson.day)) {
                        dayMap.get(lesson.day).add(lesson);
                    }
                }

                displayLessons(dayMap, days);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ExamActivity.this, "Failed to load lessons: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayLessons(Map<String, List<ListActivity.Lesson>> dayMap, String[] days) {
        for (String day : days) {
            List<ListActivity.Lesson> lessons = dayMap.get(day);
            if (lessons != null && !lessons.isEmpty()) {
                TextView dayHeader = new TextView(this);
                dayHeader.setText(day);
                dayHeader.setTextSize(22);
                dayHeader.setPadding(0, 32, 0, 16);
                layoutExams.addView(dayHeader);

                for (ListActivity.Lesson lesson : lessons) {
                    float finalW = lesson.weights != null ? lesson.weights.finalWeight : 0f;
                    float midtermW = lesson.weights != null ? lesson.weights.midtermWeight : 0f;
                    float quizW = lesson.weights != null ? lesson.weights.quizWeight : 0f;
                    float labW = lesson.weights != null ? lesson.weights.labWeight : 0f;

                    TextView tvTitle = new TextView(this);
                    tvTitle.setText(lesson.name + " - " + lesson.code + " (" + lesson.day + ", " + lesson.time + ")");
                    tvTitle.setTextSize(20);
                    tvTitle.setPadding(0, 8, 0, 8);
                    layoutExams.addView(tvTitle);

                    EditText etFinal = createEditText("Final Grade (" + (int) finalW + "%)");
                    EditText etMidterm = createEditText("Midterm Grade (" + (int) midtermW + "%)");
                    EditText etQuiz = createEditText("Quiz Grade (" + (int) quizW + "%)");
                    EditText etLab = createEditText("Lab Grade (" + (int) labW + "%)");
                    TextView tvResult = new TextView(this);
                    tvResult.setPadding(0, 12, 0, 16);

                    layoutExams.addView(etFinal);
                    layoutExams.addView(etMidterm);
                    layoutExams.addView(etQuiz);
                    layoutExams.addView(etLab);
                    layoutExams.addView(tvResult);

                    TextWatcher watcher = new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                            calculateGrade(etFinal, etMidterm, etQuiz, etLab, tvResult, finalW, midtermW, quizW, labW);
                        }
                        @Override public void afterTextChanged(Editable s) {}
                    };

                    etFinal.addTextChangedListener(watcher);
                    etMidterm.addTextChangedListener(watcher);
                    etQuiz.addTextChangedListener(watcher);
                    etLab.addTextChangedListener(watcher);
                }
            }
        }
    }

    private EditText createEditText(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return et;
    }

    private void calculateGrade(EditText etFinal, EditText etMidterm, EditText etQuiz, EditText etLab,
                                TextView tvResult, float finalW, float midtermW, float quizW, float labW) {
        try {
            float finalGrade = Float.parseFloat(etFinal.getText().toString());
            float midtermGrade = Float.parseFloat(etMidterm.getText().toString());
            float quizGrade = Float.parseFloat(etQuiz.getText().toString());
            float labGrade = Float.parseFloat(etLab.getText().toString());

            float total = (finalGrade * finalW + midtermGrade * midtermW + quizGrade * quizW + labGrade * labW) / 100;

            String letter = getLetterGrade(total);
            tvResult.setText(String.format("Total: %.2f \n Grade: %s", total, letter));
        } catch (Exception e) {
            tvResult.setText("Please enter all grades to calculate.");
        }
    }

    private String getLetterGrade(float score) {
        if (score >= 90) return "AA";
        else if (score >= 80) return "BA";
        else if (score >= 70) return "BB";
        else if (score >= 65) return "CB";
        else if (score >= 60) return "CC";
        else if (score >= 55) return "DC";
        else if (score >= 50) return "DD";
        else if (score >= 36) return "FD";
        else return "FF";
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return toggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item);
    }
}
