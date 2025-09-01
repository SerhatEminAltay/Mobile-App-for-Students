package com.journaldev.studymate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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

public class ProfileActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navView;
    ActionBarDrawerToggle toggle;

    EditText etName, etSurname, etEmail, etPassword;
    EditText etAge, etUniversity, etDepartment, etStudentNo, etFavCourse;
    Button btnSave, btnBackHome;
    DatabaseReference usersRef;
    String currentUserKey;
    String currentUserEmail;

    SharedPreferences localPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        localPrefs = getSharedPreferences("profile_local_data", MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.putExtra("user_email", currentUserEmail);
                startActivity(intent);
            } else if (id == R.id.nav_lessons) {
                Intent intent = new Intent(this, ListActivity.class);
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
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        etAge = findViewById(R.id.etAge);
        etUniversity = findViewById(R.id.etUniversity);
        etDepartment = findViewById(R.id.etDepartment);
        etStudentNo = findViewById(R.id.etStudentNo);
        etFavCourse = findViewById(R.id.etFavCourse);

        btnSave = findViewById(R.id.btnSave);
        btnBackHome = findViewById(R.id.btnBackHome);

        currentUserEmail = getIntent().getStringExtra("user_email");
        if (currentUserEmail == null) {
            Toast.makeText(this, "User information could not be obtained.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUserProfile();

        btnSave.setOnClickListener(v -> updateUserProfile());

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
            intent.putExtra("user_email", currentUserEmail);
            startActivity(intent);
            finish();
        });
    }

    private void loadUserProfile() {
        usersRef.orderByChild("email").equalTo(currentUserEmail)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot userSnap : snapshot.getChildren()) {
                                currentUserKey = userSnap.getKey();

                                etName.setText(userSnap.child("name").getValue(String.class));
                                etSurname.setText(userSnap.child("surname").getValue(String.class));
                                etEmail.setText(userSnap.child("email").getValue(String.class));
                                etPassword.setText(userSnap.child("password").getValue(String.class));
                                break;
                            }
                        } else {
                            Toast.makeText(ProfileActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ProfileActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

        etAge.setText(localPrefs.getString("age", ""));
        etUniversity.setText(localPrefs.getString("university", ""));
        etDepartment.setText(localPrefs.getString("department", ""));
        etStudentNo.setText(localPrefs.getString("studentNo", ""));
        etFavCourse.setText(localPrefs.getString("favCourse", ""));
    }

    private void updateUserProfile() {
        if (currentUserKey == null) {
            Toast.makeText(this, "User information could not be obtained, update is not possible", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etName.getText().toString().trim();
        String surname = etSurname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        String age = etAge.getText().toString().trim();
        String university = etUniversity.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();
        String studentNo = etStudentNo.getText().toString().trim();
        String favCourse = etFavCourse.getText().toString().trim();

        if (name.isEmpty() || surname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Name, Surname, email and password can not be blank!", Toast.LENGTH_SHORT).show();
            return;
        }

        usersRef.child(currentUserKey).child("name").setValue(name);
        usersRef.child(currentUserKey).child("surname").setValue(surname);
        usersRef.child(currentUserKey).child("email").setValue(email);
        usersRef.child(currentUserKey).child("password").setValue(password);
        usersRef.child(currentUserKey).child("fullname").setValue(name + " " + surname);

        SharedPreferences.Editor editor = localPrefs.edit();
        editor.putString("age", age);
        editor.putString("university", university);
        editor.putString("department", department);
        editor.putString("studentNo", studentNo);
        editor.putString("favCourse", favCourse);
        editor.apply();

        Toast.makeText(this, "Profile successfully updated", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
        intent.putExtra("user_email", email);
        startActivity(intent);
        finish();
    }
}
