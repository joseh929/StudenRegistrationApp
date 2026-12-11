package com.example.studentregistration;

import android.content.Intent;
import java.io.Serializable;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etFullName, etIdNo, etRegNo;
    private RadioGroup rgGender;
    private Spinner spnDepartment, spnCourse;
    private Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootScrollView), (v, insets) -> {
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            v.setPadding(0, statusBarHeight, 0, insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom);
            return insets;
        });

        // Bind UI Elements
        etFullName = findViewById(R.id.etFullName);
        etIdNo = findViewById(R.id.etIdNo);
        etRegNo = findViewById(R.id.etRegNo);
        rgGender = findViewById(R.id.rgGender);
        spnDepartment = findViewById(R.id.spnDepartment);
        spnCourse = findViewById(R.id.spnCourse);
        btnNext = findViewById(R.id.btnNext);

        // Populate Department Spinner
        ArrayAdapter<CharSequence> deptAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.departments_array,
                R.layout.spinner_item
        );
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnDepartment.setAdapter(deptAdapter);

        // Populate Course Spinner
        ArrayAdapter<CharSequence> courseAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.courses_array,
                android.R.layout.simple_spinner_item
        );
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCourse.setAdapter(courseAdapter);

        // Navigation click listener
        btnNext.setOnClickListener(v -> validateAndProceed());
    }

    private void validateAndProceed() {
        String fullName = etFullName.getText().toString().trim();
        String idNo = etIdNo.getText().toString().trim();
        String regNo = etRegNo.getText().toString().trim();

        if (fullName.isEmpty()) {
            etFullName.setError("Full name is required");
            etFullName.requestFocus();
            return;
        }

        if (idNo.isEmpty()) {
            etIdNo.setError("ID Number is required");
            etIdNo.requestFocus();
            return;
        }

        if (regNo.isEmpty()) {
            etRegNo.setError("Registration Number is required");
            etRegNo.requestFocus();
            return;
        }

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton selectedRb = findViewById(selectedGenderId);
        String gender = selectedRb.getText().toString();

        if (spnDepartment.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a department", Toast.LENGTH_SHORT).show();
            return;
        }
        String department = spnDepartment.getSelectedItem().toString();

        if (spnCourse.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a course", Toast.LENGTH_SHORT).show();
            return;
        }
        String course = spnCourse.getSelectedItem().toString();

        // Populate the StudentRecord data model
        StudentRecord record = new StudentRecord();
        record.fullName = fullName;
        record.idNo = idNo;
        record.regNo = regNo;
        record.gender = gender;
        record.department = department;
        record.course = course;

        // Pass to Activity 2 (LibraryActivity)
        Intent intent = new Intent(MainActivity.this, LibraryActivity.class);
        intent.putExtra("student_data", record);
        startActivity(intent);
    }
}