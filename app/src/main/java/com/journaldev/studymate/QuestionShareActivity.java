package com.journaldev.studymate;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class QuestionShareActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_GALLERY_PERMISSION = 101;
    private static final int REQUEST_IMAGE_CAPTURE = 200;
    private static final int REQUEST_IMAGE_PICK = 201;

    DrawerLayout drawerLayout;
    NavigationView navView;
    ActionBarDrawerToggle toggle;
    LinearLayout layoutQuestions;
    DatabaseReference lessonsRef;
    Lesson currentLessonForPhoto = null;
    String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_share);

        lessonsRef = FirebaseDatabase.getInstance().getReference("lessons");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        layoutQuestions = findViewById(R.id.layoutQuestions);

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
            } else if (id == R.id.nav_exams) {
                intent = new Intent(this, ExamActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_logout) {
                intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else if (id == R.id.nav_question_share) {

            }
            drawerLayout.closeDrawers();
            return true;
        });

        Button btnBackToHome = findViewById(R.id.btnBackToHome);
        btnBackToHome.setOnClickListener(v -> {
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
                layoutQuestions.removeAllViews();

                TextView tvDescription = new TextView(QuestionShareActivity.this);
                tvDescription.setText("This page helps students share their questions.");
                tvDescription.setTextSize(16);
                tvDescription.setPadding(16, 16, 16, 32);
                layoutQuestions.addView(tvDescription);

                if (!snapshot.exists()) {
                    TextView tvNoLesson = new TextView(QuestionShareActivity.this);
                    tvNoLesson.setText("Öncelikle My Lessons kısmından ders ekleyiniz.");
                    tvNoLesson.setTextSize(16);
                    layoutQuestions.addView(tvNoLesson);
                } else {
                    for (DataSnapshot lessonSnap : snapshot.getChildren()) {
                        Lesson lesson = lessonSnap.getValue(Lesson.class);
                        if (lesson != null) {
                            addLessonEntry(lesson);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(QuestionShareActivity.this, "Failed to load lessons.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addLessonEntry(Lesson lesson) {
        TextView tvLessonTitle = new TextView(this);
        tvLessonTitle.setText(lesson.name + " - " + lesson.code + " (" + lesson.day + ", " + lesson.time + ")");
        tvLessonTitle.setTextSize(18);
        tvLessonTitle.setPadding(0, 24, 0, 8);
        layoutQuestions.addView(tvLessonTitle);

        LinearLayout btnContainer = new LinearLayout(this);
        btnContainer.setOrientation(LinearLayout.HORIZONTAL);
        btnContainer.setPadding(0, 0, 0, 24);

        Button btnGallery = new Button(this);
        btnGallery.setText("Select from Gallery");
        btnGallery.setOnClickListener(v -> {
            currentLessonForPhoto = lesson;
            checkGalleryPermissionAndOpen();
        });

        Button btnCamera = new Button(this);
        btnCamera.setText("Take Photo");
        btnCamera.setOnClickListener(v -> {
            currentLessonForPhoto = lesson;
            checkCameraPermissionAndOpen();
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        params.setMargins(8, 0, 8, 0);

        btnContainer.addView(btnGallery, params);
        btnContainer.addView(btnCamera, params);

        layoutQuestions.addView(btnContainer);
    }

    private void checkGalleryPermissionAndOpen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_GALLERY_PERMISSION);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_GALLERY_PERMISSION);
            } else {
                openGallery();
            }
        }
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            openCamera();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_GALLERY_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Gallery permission is required.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_PICK) {
                Uri selectedImage = data.getData();
                Toast.makeText(this, "Image selected from gallery for lesson: " + currentLessonForPhoto.name, Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_IMAGE_CAPTURE) {
                Toast.makeText(this, "Photo taken for lesson: " + currentLessonForPhoto.name, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return toggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item);
    }

    public static class Lesson {
        public String key;
        public String name;
        public String code;
        public String day;
        public String time;

        public Weights weights;

        public Lesson() {}

        public static class Weights {
            public float finalWeight;
            public float midtermWeight;
            public float quizWeight;
            public float labWeight;

            public Weights() {}
        }
    }
}
